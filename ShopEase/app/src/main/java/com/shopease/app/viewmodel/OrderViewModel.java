package com.shopease.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.shopease.app.data.model.Address;
import com.shopease.app.data.model.Order;
import com.shopease.app.data.model.ReturnRequest;
import com.shopease.app.data.repository.AddressRepository;
import com.shopease.app.data.repository.OrderRepository;
import com.shopease.app.utils.Result;

import java.util.List;

public class OrderViewModel extends ViewModel {
    private final AddressRepository addressRepo = new AddressRepository();
    private final OrderRepository orderRepo = new OrderRepository();

    public LiveData<List<Address>> getAddresses() { return addressRepo.getAddresses(); }
    public void saveAddress(Address address) { addressRepo.saveAddress(address); }
    public void deleteAddress(String id) { addressRepo.deleteAddress(id); }

    public LiveData<Result<List<Order>>> getOrders() { return orderRepo.getOrders(); }
    public LiveData<Result<Order>> getOrderById(String id) { return orderRepo.getOrderById(id); }
    public LiveData<Result<Order>> placeOrder(Order order) { return orderRepo.placeOrder(order); }
    public LiveData<Result<Order>> cancelOrder(String orderId, String reason) { return orderRepo.cancelOrder(orderId, reason); }
    public LiveData<Result<ReturnRequest>> submitReturn(Order order, String reason, String notes) {
        return orderRepo.submitReturnRequest(order, reason, notes);
    }
}
