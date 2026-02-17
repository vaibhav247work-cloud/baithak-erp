package com.baithak.modules.commerce.controller;

import com.baithak.common.response.ApiResponse;
import com.baithak.modules.commerce.dto.*;
import com.baithak.modules.commerce.service.CommerceService;
import com.baithak.security.annotation.RoleRequired;
import com.baithak.security.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Commerce Engine", description = "Vendors, Inventory, Requests, Billing, PO APIs")
public class CommerceController {

    private final CommerceService commerceService;

    // ── Vendors ──

    @PostMapping("/api/vendors")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create vendor")
    public ResponseEntity<ApiResponse<VendorResponse>> createVendor(
            @Valid @RequestBody VendorRequest req, @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vendor created", commerceService.createVendor(req, user)));
    }

    @GetMapping("/api/vendors")
    @Operation(summary = "List vendors")
    public ResponseEntity<ApiResponse<List<VendorResponse>>> listVendors() {
        return ResponseEntity.ok(ApiResponse.success("Vendors retrieved", commerceService.getAllVendors()));
    }

    // ── Inventory ──

    @PostMapping("/api/inventory/items")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create inventory item")
    public ResponseEntity<ApiResponse<InventoryItemResponse>> createItem(
            @Valid @RequestBody InventoryItemRequest req, @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item created", commerceService.createInventoryItem(req, user)));
    }

    @GetMapping("/api/inventory/items")
    @Operation(summary = "List inventory items")
    public ResponseEntity<ApiResponse<List<InventoryItemResponse>>> listItems() {
        return ResponseEntity.ok(ApiResponse.success("Items retrieved", commerceService.getAllItems()));
    }

    @GetMapping("/api/inventory/ledger/{itemId}")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "View inventory ledger for an item")
    public ResponseEntity<ApiResponse<List<LedgerEntryResponse>>> getLedger(@PathVariable int itemId) {
        return ResponseEntity.ok(ApiResponse.success("Ledger retrieved", commerceService.getItemLedger(itemId)));
    }

    // ── Requests ──

    @PostMapping("/api/requests")
    @RoleRequired({ "SADSYA" })
    @Operation(summary = "Raise a request")
    public ResponseEntity<ApiResponse<RequestResponse>> createRequest(
            @Valid @RequestBody CreateRequestDTO req, @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Request created", commerceService.createRequest(req, user)));
    }

    @GetMapping("/api/requests")
    @Operation(summary = "List all requests")
    public ResponseEntity<ApiResponse<List<RequestResponse>>> listRequests() {
        return ResponseEntity.ok(ApiResponse.success("Requests retrieved", commerceService.getAllRequests()));
    }

    @GetMapping("/api/requests/{id}")
    @Operation(summary = "Get request details")
    public ResponseEntity<ApiResponse<RequestResponse>> getRequest(@PathVariable int id) {
        return ResponseEntity.ok(ApiResponse.success("Request retrieved", commerceService.getRequestById(id)));
    }

    @PatchMapping("/api/requests/{id}/status")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Update request status")
    public ResponseEntity<ApiResponse<RequestResponse>> updateRequestStatus(
            @PathVariable int id, @Valid @RequestBody UpdateRequestStatusDTO dto, @AuthenticationPrincipal User user) {
        return ResponseEntity
                .ok(ApiResponse.success("Status updated", commerceService.updateRequestStatus(id, dto, user)));
    }

    @PostMapping("/api/requests/{id}/items/{itemId}/vendor-confirm")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Vendor confirmation for a request item")
    public ResponseEntity<ApiResponse<RequestItemResponse>> vendorConfirm(
            @PathVariable int id, @PathVariable int itemId, @Valid @RequestBody VendorConfirmDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("Vendor status updated",
                commerceService.confirmVendor(id, itemId, dto.vendorStatus())));
    }

    // ── Allocations ──

    @PostMapping("/api/allocations")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Allocate stock to a request item")
    public ResponseEntity<ApiResponse<Void>> allocate(
            @Valid @RequestBody AllocationRequest req, @AuthenticationPrincipal User user) {
        commerceService.allocateStock(req, user);
        return ResponseEntity.ok(ApiResponse.success("Stock allocated", null));
    }

    // ── Deliveries ──

    @PostMapping("/api/deliveries")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Create a delivery")
    public ResponseEntity<ApiResponse<Void>> createDelivery(
            @Valid @RequestBody CreateDeliveryDTO dto, @AuthenticationPrincipal User user) {
        commerceService.createDelivery(dto.requestId(), dto.items(), user);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Delivery created", null));
    }

    @PatchMapping("/api/deliveries/{id}/status")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Update delivery status")
    public ResponseEntity<ApiResponse<Void>> updateDeliveryStatus(
            @PathVariable int id, @Valid @RequestBody UpdateDeliveryStatusDTO dto, @AuthenticationPrincipal User user) {
        commerceService.updateDeliveryStatus(id, dto.status(), user);
        return ResponseEntity.ok(ApiResponse.success("Delivery status updated", null));
    }

    // ── Billing ──

    @PostMapping("/api/bills/generate")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Generate bill from a delivered delivery")
    public ResponseEntity<ApiResponse<BillResponse>> generateBill(
            @Valid @RequestBody GenerateBillDTO dto, @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Bill generated", commerceService.generateBill(dto.deliveryId(), user)));
    }

    @GetMapping("/api/bills")
    @Operation(summary = "List all bills")
    public ResponseEntity<ApiResponse<List<BillResponse>>> listBills() {
        return ResponseEntity.ok(ApiResponse.success("Bills retrieved", commerceService.getAllBills()));
    }

    @PostMapping("/api/bills/{id}/payments")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Record payment on a bill")
    public ResponseEntity<ApiResponse<Void>> recordPayment(
            @PathVariable int id, @Valid @RequestBody PaymentRequest req, @AuthenticationPrincipal User user) {
        commerceService.recordBillPayment(id, req, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Payment recorded", null));
    }

    // ── Credit Limit ──

    @GetMapping("/api/baithak/{id}/credit-limit")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "View credit limit for a Baithak")
    public ResponseEntity<ApiResponse<CreditLimitResponse>> getCreditLimit(@PathVariable int id) {
        return ResponseEntity.ok(ApiResponse.success("Credit limit retrieved", commerceService.getCreditLimit(id)));
    }

    @PutMapping("/api/baithak/{id}/credit-limit")
    @RoleRequired({ "SUPER_ADMIN" })
    @Operation(summary = "Set credit limit for a Baithak")
    public ResponseEntity<ApiResponse<CreditLimitResponse>> setCreditLimit(
            @PathVariable int id, @Valid @RequestBody SetCreditLimitDTO dto, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Credit limit updated",
                commerceService.setCreditLimit(id, dto.creditLimit(), user)));
    }

    // ── Advance Payments ──

    @PostMapping("/api/advance-payments")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Record advance payment")
    public ResponseEntity<ApiResponse<Void>> advancePayment(
            @Valid @RequestBody AdvancePaymentDTO dto, @AuthenticationPrincipal User user) {
        commerceService.recordAdvancePayment(dto.requestItemId(), dto.baithakId(), dto.payment(), user);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Advance recorded", null));
    }

    // ── Purchase Orders ──

    @PostMapping("/api/purchase-orders")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN" })
    @Operation(summary = "Create purchase order")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> createPO(
            @Valid @RequestBody CreatePurchaseOrderDTO dto, @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("PO created", commerceService.createPO(dto, user)));
    }

    @PatchMapping("/api/purchase-orders/{id}/receive")
    @RoleRequired({ "SUPER_ADMIN", "ADMIN", "STAFF" })
    @Operation(summary = "Receive goods from PO → updates inventory ledger")
    public ResponseEntity<ApiResponse<Void>> receivePO(
            @PathVariable int id, @AuthenticationPrincipal User user) {
        commerceService.receivePO(id, user);
        return ResponseEntity.ok(ApiResponse.success("PO received, inventory updated", null));
    }
}
