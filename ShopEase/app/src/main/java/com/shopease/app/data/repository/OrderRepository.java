package com.shopease.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentSnapshot;
import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Order;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.ReturnRequest;
import com.shopease.app.data.remote.FirebaseManager;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.Result;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

public class OrderRepository {
    private final FirebaseManager fm = FirebaseManager.getInstance();
    private final LocalStore local = LocalStore.getInstance();

    private String uid() {
        if (fm.isFirebaseEnabled() && fm.getAuth().getCurrentUser() != null) {
            return fm.getAuth().getCurrentUser().getUid();
        }
        String u = local.getCurrentUid();
        return u != null ? u : "guest";
    }

    public LiveData<Result<List<Order>>> getOrders() {
        MutableLiveData<Result<List<Order>>> live = new MutableLiveData<>();
        String userId = uid();
        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            live.setValue(Result.loading());
            fm.getFirestore().collection(Constants.COL_ORDERS)
                    .whereEqualTo("userId", userId)
                    .get()
                    .addOnSuccessListener(snap -> {
                        List<Order> list = new ArrayList<>();
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            Order o = d.toObject(Order.class);
                            if (o != null) list.add(o);
                        }
                        Collections.sort(list, (a, b) -> Long.compare(b.getPlacedAt(), a.getPlacedAt()));
                        local.saveOrders(userId, list);
                        live.setValue(Result.success(list));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.success(sortedLocalOrders(userId))));
        } else {
            live.setValue(Result.success(sortedLocalOrders(userId)));
        }
        return live;
    }

    private List<Order> sortedLocalOrders(String userId) {
        List<Order> list = local.getOrders(userId);
        Collections.sort(list, (a, b) -> Long.compare(b.getPlacedAt(), a.getPlacedAt()));
        return list;
    }

    public LiveData<Result<Order>> getOrderById(String orderId) {
        MutableLiveData<Result<Order>> live = new MutableLiveData<>();
        String userId = uid();
        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_ORDERS).document(orderId).get()
                    .addOnSuccessListener(doc -> {
                        Order o = doc.toObject(Order.class);
                        if (o != null) live.setValue(Result.success(o));
                        else findLocalOrder(userId, orderId, live);
                    })
                    .addOnFailureListener(e -> findLocalOrder(userId, orderId, live));
        } else {
            findLocalOrder(userId, orderId, live);
        }
        return live;
    }

    private void findLocalOrder(String userId, String orderId, MutableLiveData<Result<Order>> live) {
        for (Order o : local.getOrders(userId)) {
            if (o.getOrderId().equals(orderId)) {
                live.setValue(Result.success(o));
                return;
            }
        }
        live.setValue(Result.error("Order not found"));
    }

    /**
     * Validates stock & current selling prices before creating an order,
     * assigns a unique ShopEase Order ID, and decrements inventory.
     */
    public LiveData<Result<Order>> placeOrder(Order order) {
        MutableLiveData<Result<Order>> live = new MutableLiveData<>();
        live.setValue(Result.loading());
        String userId = uid();

        // Validate prices & stock against local catalog snapshot
        List<Product> products = local.getProducts();
        double verifiedSubtotal = 0;
        double verifiedProductDiscount = 0;

        for (CartItem item : order.getItems()) {
            Product matched = null;
            for (Product p : products) {
                if (p.getId().equals(item.getProductId())) {
                    matched = p;
                    break;
                }
            }
            if (matched != null) {
                if (matched.getStock() < item.getQuantity()) {
                    live.setValue(Result.error("Insufficient stock for " + matched.getName()
                            + " (only " + matched.getStock() + " left)."));
                    return live;
                }
                item.setSellingPrice(matched.getSellingPrice());
                item.setOriginalPrice(matched.getOriginalPrice());
                matched.setStock(matched.getStock() - item.getQuantity());
            }
            verifiedSubtotal += item.getSellingPrice() * item.getQuantity();
            verifiedProductDiscount += Math.max(0, (item.getOriginalPrice() - item.getSellingPrice())) * item.getQuantity();
        }

        double delivery = (verifiedSubtotal >= Constants.FREE_DELIVERY_THRESHOLD) ? 0 : Constants.STANDARD_DELIVERY_CHARGE;
        if ("FREESHIP".equalsIgnoreCase(order.getCouponCode())) {
            delivery = 0;
        }
        double total = Math.max(0, verifiedSubtotal - order.getCouponDiscount() + delivery);

        String orderId = String.format(Locale.ENGLISH, "SE-2026-%04d", 1000 + new Random().nextInt(9000));
        long now = System.currentTimeMillis();

        order.setOrderId(orderId);
        order.setUserId(userId);
        order.setSubtotal(verifiedSubtotal);
        order.setProductDiscount(verifiedProductDiscount);
        order.setDeliveryCharge(delivery);
        order.setTotalAmount(total);
        order.setStatus(Constants.PAY_COD.equals(order.getPaymentMethod())
                ? Order.STATUS_PLACED : Order.STATUS_CONFIRMED);
        order.setPlacedAt(now);
        order.setEstimatedDeliveryAt(now + 4 * 86400000L);

        local.saveProducts(products);
        List<Order> existing = local.getOrders(userId);
        existing.add(0, order);
        local.saveOrders(userId, existing);

        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_ORDERS).document(orderId).set(order)
                    .addOnSuccessListener(v -> live.setValue(Result.success(order)))
                    .addOnFailureListener(e -> live.setValue(Result.success(order)));
        } else {
            live.setValue(Result.success(order));
        }
        return live;
    }

    public LiveData<Result<Order>> cancelOrder(String orderId, String reason) {
        MutableLiveData<Result<Order>> live = new MutableLiveData<>();
        String userId = uid();
        List<Order> orders = local.getOrders(userId);
        Order target = null;
        for (Order o : orders) {
            if (o.getOrderId().equals(orderId)) {
                o.setStatus(Order.STATUS_CANCELLED);
                o.setCancelReason(reason);
                target = o;
                break;
            }
        }
        if (target == null) {
            live.setValue(Result.error("Order not found"));
            return live;
        }
        local.saveOrders(userId, orders);

        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            Order finalTarget = target;
            fm.getFirestore().collection(Constants.COL_ORDERS).document(orderId)
                    .update("status", Order.STATUS_CANCELLED, "cancelReason", reason)
                    .addOnSuccessListener(v -> live.setValue(Result.success(finalTarget)))
                    .addOnFailureListener(e -> live.setValue(Result.success(finalTarget)));
        } else {
            live.setValue(Result.success(target));
        }
        return live;
    }

    public LiveData<Result<ReturnRequest>> submitReturnRequest(Order order, String reason, String notes) {
        MutableLiveData<Result<ReturnRequest>> live = new MutableLiveData<>();
        String userId = uid();
        ReturnRequest req = new ReturnRequest(
                "RET-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                order.getOrderId(), userId, reason, notes,
                order.getTotalAmount(), "Requested", System.currentTimeMillis());

        List<ReturnRequest> returns = local.getReturnRequests();
        returns.add(0, req);
        local.saveReturnRequests(returns);

        List<Order> orders = local.getOrders(userId);
        for (Order o : orders) {
            if (o.getOrderId().equals(order.getOrderId())) {
                o.setStatus(Order.STATUS_RETURN_REQUESTED);
                break;
            }
        }
        local.saveOrders(userId, orders);

        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_RETURN_REQUESTS).document(req.getId()).set(req);
            fm.getFirestore().collection(Constants.COL_ORDERS).document(order.getOrderId())
                    .update("status", Order.STATUS_RETURN_REQUESTED);
        }
        live.setValue(Result.success(req));
        return live;
    }
}
