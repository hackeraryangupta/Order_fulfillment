package com.fulfillment.inventory_service.service;
import com.fulfillment.inventory_service.entity.ReservationStatus;
import com.fulfillment.inventory_service.dto.InventoryResponse;
import com.fulfillment.inventory_service.dto.ReplenishmentRequest;
import com.fulfillment.inventory_service.dto.ReservationRequest;
import com.fulfillment.inventory_service.dto.ReservationResponse;
import com.fulfillment.inventory_service.entity.Inventory;
import com.fulfillment.inventory_service.entity.Reservation;
import com.fulfillment.inventory_service.exception.InvalidReservationException;
import com.fulfillment.inventory_service.exception.ResourceNotFoundException;
import com.fulfillment.inventory_service.repository.InventoryRepository;
import com.fulfillment.inventory_service.repository.ReservationRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ReservationRepository reservationRepository;
    public InventoryService(
            InventoryRepository inventoryRepository,
            ReservationRepository reservationRepository
    ){
        this.inventoryRepository=inventoryRepository;
        this.reservationRepository=reservationRepository;
    }
    public InventoryResponse getInventory(String sku){
        Inventory inventory=inventoryRepository.findBySku(sku)
                .orElseThrow(()->
                        new RuntimeException(
                                "Inevntory not found for SKU:"+sku
                        ));
        return new InventoryResponse(
                inventory.getSku(),
                inventory.getAvailableQuantity()
        );
    }
    @Transactional
public InventoryResponse replenish(
        String sku,
        ReplenishmentRequest request
) {

    Inventory inventory = inventoryRepository
            .findBySku(sku)
            .orElseGet(() -> {
                Inventory newInventory = new Inventory();
                newInventory.setSku(sku);
                newInventory.setAvailableQuantity(0);
                return newInventory;
            });

    inventory.setAvailableQuantity(
            inventory.getAvailableQuantity() + request.getQuantity()
    );

    Inventory savedInventory = inventoryRepository.save(inventory);

    return new InventoryResponse(
            savedInventory.getSku(),
            savedInventory.getAvailableQuantity()
    );
}
   
    @Transactional
    public ReservationResponse reserve(
            String orderId,
            ReservationRequest request
    ){
        Reservation existing =reservationRepository.findByOrderId(orderId).orElse(null);
        if(existing !=null){
            return returnExistingOrThrow(existing,request);
        }
        Inventory inventory=inventoryRepository.findBySkuForUpdate(request.getSku()).orElse(null);
        existing=reservationRepository.findByOrderId(orderId).orElse(null);
        if(existing !=null){
            return returnExistingOrThrow(existing,request);
        }
        if(inventory==null){
            return saveReservation(
                    orderId,
                    request,
                    ReservationStatus.UNAVAILABLE
            );
        }
        int updatedRows=inventoryRepository.deductStock(
                request.getSku(),
                request.getQuantity()
        );
        if(updatedRows==1){
            return saveReservation(
                    orderId,
                    request,
                    ReservationStatus.RESERVED
            );
        }
        return saveReservation(
                orderId,
                request,
                ReservationStatus.UNAVAILABLE
        );
    }
    private ReservationResponse saveReservation(
            String orderId,
            ReservationRequest request,
            ReservationStatus status
    ){
        Reservation reservation=new Reservation(
                null,
                orderId,
                request.getSku(),
                request.getQuantity(),
                status
        );
        reservationRepository.save(reservation);
        return new ReservationResponse(
                orderId,
                request.getSku(),
                request.getQuantity(),
                status
        );
    }
    private ReservationResponse returnExistingOrThrow(
            Reservation existing,
            ReservationRequest request){
        boolean samePayload=
                existing.getSku().equals(request.getSku())
                && existing.getQuantity().equals(request.getQuantity());
        if(!samePayload){
            throw new InvalidReservationException(
                    "Order ID already exists with a different SKU or quantity"
            );
        }
        return new ReservationResponse(
                existing.getOrderId(),
                existing.getSku(),
                existing.getQuantity(),
                existing.getStatus()
        );
    }
    public ReservationResponse getReservation(String orderId
    ){
        Reservation reservation=reservationRepository.
                findByOrderId(orderId)
                .orElseThrow(()->
                        new ResourceNotFoundException(
                                "Reservation not found for orders:"+ orderId
                        ));
        return new ReservationResponse(
                reservation.getOrderId(),
                reservation.getSku(),
                reservation.getQuantity(),
                reservation.getStatus()
        );
    }
}
