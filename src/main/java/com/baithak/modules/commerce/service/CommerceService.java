package com.baithak.modules.commerce.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.modules.baithak.entity.Baithak;
import com.baithak.modules.baithak.repository.BaithakRepository;
import com.baithak.modules.commerce.dto.*;
import com.baithak.modules.commerce.entity.*;
import com.baithak.modules.commerce.repository.*;
import com.baithak.modules.sadsya.entity.Sadsya;
import com.baithak.modules.sadsya.repository.SadsyaRepository;
import com.baithak.security.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommerceService {

    private final VendorRepository vendorRepository;
    private final InventoryItemRepository itemRepository;
    private final InventoryLedgerRepository ledgerRepository;
    private final BaithakCreditLimitRepository creditLimitRepository;
    private final BaithakRequestRepository requestRepository;
    private final BaithakRequestItemRepository requestItemRepository;
    private final BaithakAllocationRepository allocationRepository;
    private final BaithakDeliveryRepository deliveryRepository;
    private final BaithakDeliveryItemRepository deliveryItemRepository;
    private final BaithakBillRepository billRepository;
    private final BaithakBillItemRepository billItemRepository;
    private final BaithakBillPaymentRepository billPaymentRepository;
    private final BaithakAdvancePaymentRepository advancePaymentRepository;
    private final PurchaseOrderRepository poRepository;
    private final PurchaseOrderItemRepository poItemRepository;
    private final VendorBillRepository vendorBillRepository;
    private final BaithakRepository baithakRepository;
    private final SadsyaRepository sadsyaRepository;

    // ═══════════════════════ VENDOR ═══════════════════════

    @Transactional
    public VendorResponse createVendor(VendorRequest req, User user) {
        Vendor v = new Vendor();
        v.setVendorName(req.vendorName());
        v.setContactPerson(req.contactPerson());
        v.setEmail(req.email());
        v.setMobile(req.mobile());
        v.setAddress(req.address());
        v.setCreatedBy(user.getUserId());
        v = vendorRepository.save(v);
        log.info("Vendor created: '{}' by {}", v.getVendorName(), user.getEmail());
        return toVendorResponse(v);
    }

    @Transactional(readOnly = true)
    public List<VendorResponse> getAllVendors() {
        return vendorRepository.findAll().stream().map(CommerceService::toVendorResponse).collect(Collectors.toList());
    }

    // ═══════════════════════ INVENTORY ═══════════════════════

    @Transactional
    public InventoryItemResponse createInventoryItem(InventoryItemRequest req, User user) {
        if (req.itemCode() != null && itemRepository.existsByItemCode(req.itemCode())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Conflict",
                    "Item code '" + req.itemCode() + "' already exists");
        }
        Vendor vendor = null;
        if (req.vendorId() != null) {
            vendor = vendorRepository.findById(req.vendorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vendor", "vendorId", req.vendorId()));
        }
        InventoryItem item = new InventoryItem();
        item.setItemName(req.itemName());
        item.setItemCode(req.itemCode());
        item.setItemType(req.itemType() != null ? req.itemType() : ItemType.STOCK);
        item.setCategory(req.category());
        item.setUnit(req.unit() != null ? req.unit() : "PCS");
        item.setSadsyaPrice(req.sadsyaPrice());
        item.setVendorPrice(req.vendorPrice());
        item.setVendor(vendor);
        if (req.requiresAdvance() != null)
            item.setRequiresAdvance(req.requiresAdvance());
        if (req.advancePercentage() != null)
            item.setAdvancePercentage(req.advancePercentage());
        item.setCreatedBy(user.getUserId());
        item = itemRepository.save(item);
        log.info("Inventory item created: '{}' by {}", item.getItemName(), user.getEmail());
        return toItemResponse(item);
    }

    @Transactional(readOnly = true)
    public List<InventoryItemResponse> getAllItems() {
        return itemRepository.findAll().stream().map(CommerceService::toItemResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getItemLedger(Integer itemId) {
        itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryItem", "itemId", itemId));
        return ledgerRepository.findByItem_ItemIdOrderByCreatedAtDesc(itemId).stream()
                .map(l -> new LedgerEntryResponse(l.getLedgerId(), l.getItem().getItemId(), l.getTransactionType(),
                        l.getReferenceType(), l.getReferenceId(), l.getQuantity(), l.getBalanceAfter(),
                        l.getNotes(), l.getCreatedAt()))
                .collect(Collectors.toList());
    }

    // ═══════════════════════ CREDIT LIMIT ═══════════════════════

    @Transactional(readOnly = true)
    public CreditLimitResponse getCreditLimit(Integer baithakId) {
        Baithak b = baithakRepository.findById(baithakId)
                .orElseThrow(() -> new ResourceNotFoundException("Baithak", "baithakId", baithakId));
        BaithakCreditLimit cl = creditLimitRepository.findByBaithak_BaithakId(baithakId).orElse(null);
        BigDecimal limit = cl != null ? cl.getCreditLimit() : BigDecimal.ZERO;
        BigDecimal outstanding = billRepository.sumOutstandingByBaithakId(baithakId);
        return new CreditLimitResponse(baithakId, b.getBaithakName(), limit, outstanding, limit.subtract(outstanding));
    }

    @Transactional
    public CreditLimitResponse setCreditLimit(Integer baithakId, BigDecimal newLimit, User user) {
        Baithak b = baithakRepository.findById(baithakId)
                .orElseThrow(() -> new ResourceNotFoundException("Baithak", "baithakId", baithakId));
        BaithakCreditLimit cl = creditLimitRepository.findByBaithak_BaithakId(baithakId)
                .orElseGet(() -> {
                    BaithakCreditLimit n = new BaithakCreditLimit();
                    n.setBaithak(b);
                    return n;
                });
        cl.setCreditLimit(newLimit);
        cl.setUpdatedBy(user.getUserId());
        creditLimitRepository.save(cl);
        log.info("Credit limit set to {} for '{}' by {}", newLimit, b.getBaithakName(), user.getEmail());
        BigDecimal outstanding = billRepository.sumOutstandingByBaithakId(baithakId);
        return new CreditLimitResponse(baithakId, b.getBaithakName(), newLimit, outstanding,
                newLimit.subtract(outstanding));
    }

    // ═══════════════════════ REQUEST LIFECYCLE ═══════════════════════

    @Transactional
    public RequestResponse createRequest(CreateRequestDTO req, User user) {
        Baithak baithak = baithakRepository.findById(req.baithakId())
                .orElseThrow(() -> new ResourceNotFoundException("Baithak", "baithakId", req.baithakId()));
        Sadsya sadsya = sadsyaRepository.findById(req.sadsyaId())
                .orElseThrow(() -> new ResourceNotFoundException("Sadsya", "sadsyaId", req.sadsyaId()));

        BaithakRequest request = new BaithakRequest();
        request.setBaithak(baithak);
        request.setRaisedBySadsya(sadsya);
        request.setRemarks(req.remarks());
        request.setCreatedBy(user.getUserId());
        request = requestRepository.save(request);

        for (RequestItemDTO ri : req.items()) {
            InventoryItem item = itemRepository.findById(ri.itemId())
                    .orElseThrow(() -> new ResourceNotFoundException("InventoryItem", "itemId", ri.itemId()));
            BaithakRequestItem bri = new BaithakRequestItem();
            bri.setRequest(request);
            bri.setItem(item);
            bri.setRequestedQuantity(ri.quantity());
            requestItemRepository.save(bri);
        }
        log.info("Request #{} created for '{}' by {}", request.getRequestId(), baithak.getBaithakName(),
                user.getEmail());
        return toRequestResponse(request);
    }

    @Transactional(readOnly = true)
    public List<RequestResponse> getAllRequests() {
        return requestRepository.findAll().stream().map(this::toRequestResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RequestResponse getRequestById(Integer id) {
        return toRequestResponse(findRequestOrThrow(id));
    }

    @Transactional
    public RequestResponse updateRequestStatus(Integer id, UpdateRequestStatusDTO dto, User user) {
        BaithakRequest req = findRequestOrThrow(id);
        req.setStatus(dto.status());
        if (dto.remarks() != null)
            req.setRemarks(dto.remarks());
        req.setUpdatedBy(user.getUserId());
        requestRepository.save(req);
        log.info("Request #{} status → {} by {}", id, dto.status(), user.getEmail());
        return toRequestResponse(req);
    }

    @Transactional
    public RequestItemResponse confirmVendor(Integer requestId, Integer itemId, VendorStatus vendorStatus) {
        List<BaithakRequestItem> items = requestItemRepository.findByRequest_RequestId(requestId);
        BaithakRequestItem target = items.stream()
                .filter(i -> i.getItem().getItemId().equals(itemId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("RequestItem", "itemId", itemId));
        target.setVendorStatus(vendorStatus);
        requestItemRepository.save(target);
        return toRequestItemResponse(target);
    }

    // ═══════════════════════ ALLOCATION ═══════════════════════

    @Transactional
    public void allocateStock(AllocationRequest req, User user) {
        BaithakRequestItem ri = requestItemRepository.findById(req.requestItemId())
                .orElseThrow(() -> new ResourceNotFoundException("RequestItem", "requestItemId", req.requestItemId()));
        InventoryItem item = ri.getItem();

        // Prevent negative inventory
        if (item.getQuantityOnHand() < req.quantity()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Insufficient Stock",
                    "Only " + item.getQuantityOnHand() + " available for '" + item.getItemName() + "'");
        }

        // Deduct from inventory
        item.setQuantityOnHand(item.getQuantityOnHand() - req.quantity());
        itemRepository.save(item);

        // Create allocation record
        BaithakAllocation alloc = new BaithakAllocation();
        alloc.setRequestItem(ri);
        alloc.setQuantity(req.quantity());
        alloc.setAllocatedBy(user.getUserId());
        allocationRepository.save(alloc);

        // Update request item
        ri.setAllocatedQuantity(ri.getAllocatedQuantity() + req.quantity());
        if (ri.getAllocatedQuantity() >= ri.getRequestedQuantity())
            ri.setStatus(RequestItemStatus.ALLOCATED);
        requestItemRepository.save(ri);

        // Ledger entry
        recordLedger(item, TransactionType.ISSUE, -req.quantity(), "ALLOCATION", alloc.getAllocationId(),
                "Allocated to request item #" + ri.getRequestItemId(), user.getUserId());
        log.info("Allocated {} x '{}' for request item #{}", req.quantity(), item.getItemName(), ri.getRequestItemId());
    }

    // ═══════════════════════ DELIVERY ═══════════════════════

    @Transactional
    public void createDelivery(Integer requestId, List<RequestItemDTO> items, User user) {
        BaithakRequest request = findRequestOrThrow(requestId);

        BaithakDelivery delivery = new BaithakDelivery();
        delivery.setRequest(request);
        delivery.setDeliveryDate(LocalDate.now());
        delivery.setCreatedBy(user.getUserId());
        delivery = deliveryRepository.save(delivery);

        for (RequestItemDTO di : items) {
            BaithakRequestItem ri = requestItemRepository.findById(di.itemId())
                    .orElseThrow(() -> new ResourceNotFoundException("RequestItem", "requestItemId", di.itemId()));
            InventoryItem item = ri.getItem();

            BaithakDeliveryItem dItem = new BaithakDeliveryItem();
            dItem.setDelivery(delivery);
            dItem.setRequestItem(ri);
            dItem.setItem(item);
            dItem.setQuantity(di.quantity());
            deliveryItemRepository.save(dItem);

            ri.setDeliveredQuantity(ri.getDeliveredQuantity() + di.quantity());
            if (ri.getDeliveredQuantity() >= ri.getRequestedQuantity())
                ri.setStatus(RequestItemStatus.DELIVERED);
            else
                ri.setStatus(RequestItemStatus.PARTIALLY_DELIVERED);
            requestItemRepository.save(ri);
        }
        log.info("Delivery #{} created for request #{}", delivery.getDeliveryId(), requestId);
    }

    @Transactional
    public void updateDeliveryStatus(Integer deliveryId, DeliveryStatus status, User user) {
        BaithakDelivery d = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", "deliveryId", deliveryId));
        d.setStatus(status);
        d.setUpdatedBy(user.getUserId());
        deliveryRepository.save(d);
        log.info("Delivery #{} status → {}", deliveryId, status);
    }

    // ═══════════════════════ BILLING ═══════════════════════

    @Transactional
    public BillResponse generateBill(Integer deliveryId, User user) {
        BaithakDelivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", "deliveryId", deliveryId));
        if (delivery.getStatus() != DeliveryStatus.DELIVERED) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Can only generate bill for DELIVERED deliveries");
        }

        Baithak baithak = delivery.getRequest().getBaithak();
        String billNumber = "BILL-" + System.currentTimeMillis();

        BaithakBill bill = new BaithakBill();
        bill.setBaithak(baithak);
        bill.setBillNumber(billNumber);
        bill.setDelivery(delivery);
        bill.setBillDate(LocalDate.now());
        bill.setCreatedBy(user.getUserId());
        bill = billRepository.save(bill);

        BigDecimal total = BigDecimal.ZERO;
        List<BaithakDeliveryItem> deliveryItems = deliveryItemRepository.findByDelivery_DeliveryId(deliveryId);
        for (BaithakDeliveryItem di : deliveryItems) {
            BigDecimal unitPrice = di.getItem().getSadsyaPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(di.getQuantity()));

            BaithakBillItem billItem = new BaithakBillItem();
            billItem.setBill(bill);
            billItem.setItem(di.getItem());
            billItem.setQuantity(di.getQuantity());
            billItem.setUnitPrice(unitPrice);
            billItem.setTotalPrice(lineTotal);
            billItemRepository.save(billItem);

            total = total.add(lineTotal);
        }
        bill.setTotalAmount(total);

        // Credit limit check
        BigDecimal outstanding = billRepository.sumOutstandingByBaithakId(baithak.getBaithakId());
        BaithakCreditLimit cl = creditLimitRepository.findByBaithak_BaithakId(baithak.getBaithakId()).orElse(null);
        if (cl != null && outstanding.compareTo(cl.getCreditLimit()) > 0) {
            log.warn("Credit limit exceeded for '{}': outstanding={}, limit={}", baithak.getBaithakName(), outstanding,
                    cl.getCreditLimit());
        }

        bill = billRepository.save(bill);
        log.info("Bill #{} generated for delivery #{}, total={}", billNumber, deliveryId, total);
        return new BillResponse(bill.getBillId(), billNumber, baithak.getBaithakId(), baithak.getBaithakName(),
                deliveryId, total, bill.getPaidAmount(), bill.getStatus(), bill.getBillDate(), bill.getDueDate());
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getAllBills() {
        return billRepository.findAll().stream().map(b -> new BillResponse(b.getBillId(), b.getBillNumber(),
                b.getBaithak().getBaithakId(), b.getBaithak().getBaithakName(),
                b.getDelivery() != null ? b.getDelivery().getDeliveryId() : null,
                b.getTotalAmount(), b.getPaidAmount(), b.getStatus(), b.getBillDate(), b.getDueDate()))
                .collect(Collectors.toList());
    }

    // ═══════════════════════ PAYMENTS ═══════════════════════

    @Transactional
    public void recordBillPayment(Integer billId, PaymentRequest req, User user) {
        BaithakBill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill", "billId", billId));
        BigDecimal remaining = bill.getTotalAmount().subtract(bill.getPaidAmount());
        if (req.amount().compareTo(remaining) > 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request",
                    "Payment amount exceeds remaining balance of " + remaining);
        }

        BaithakBillPayment payment = new BaithakBillPayment();
        payment.setBill(bill);
        payment.setAmount(req.amount());
        payment.setPaymentMode(req.paymentMode());
        payment.setReferenceNote(req.referenceNote());
        payment.setPaymentDate(req.paymentDate());
        payment.setCreatedBy(user.getUserId());
        billPaymentRepository.save(payment);

        bill.setPaidAmount(bill.getPaidAmount().add(req.amount()));
        if (bill.getPaidAmount().compareTo(bill.getTotalAmount()) >= 0)
            bill.setStatus(BillStatus.PAID);
        else
            bill.setStatus(BillStatus.PARTIALLY_PAID);
        billRepository.save(bill);
        log.info("Payment of {} recorded on bill #{}", req.amount(), billId);
    }

    @Transactional
    public void recordAdvancePayment(Integer requestItemId, Integer baithakId, PaymentRequest req, User user) {
        BaithakRequestItem ri = requestItemRepository.findById(requestItemId)
                .orElseThrow(() -> new ResourceNotFoundException("RequestItem", "requestItemId", requestItemId));
        Baithak baithak = baithakRepository.findById(baithakId)
                .orElseThrow(() -> new ResourceNotFoundException("Baithak", "baithakId", baithakId));

        BaithakAdvancePayment adv = new BaithakAdvancePayment();
        adv.setRequestItem(ri);
        adv.setBaithak(baithak);
        adv.setAmount(req.amount());
        adv.setPaymentMode(req.paymentMode());
        adv.setReferenceNote(req.referenceNote());
        adv.setPaymentDate(req.paymentDate());
        adv.setCreatedBy(user.getUserId());
        advancePaymentRepository.save(adv);
        log.info("Advance payment of {} for request item #{}", req.amount(), requestItemId);
    }

    // ═══════════════════════ PURCHASE ORDERS ═══════════════════════

    @Transactional
    public PurchaseOrderResponse createPO(CreatePurchaseOrderDTO req, User user) {
        Vendor vendor = vendorRepository.findById(req.vendorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", "vendorId", req.vendorId()));

        PurchaseOrder po = new PurchaseOrder();
        po.setVendor(vendor);
        po.setOrderDate(req.orderDate() != null ? req.orderDate() : LocalDate.now());
        po.setExpectedDeliveryDate(req.expectedDeliveryDate());
        po.setRemarks(req.remarks());
        po.setCreatedBy(user.getUserId());
        po = poRepository.save(po);

        BigDecimal total = BigDecimal.ZERO;
        for (POItemDTO pi : req.items()) {
            InventoryItem item = itemRepository.findById(pi.itemId())
                    .orElseThrow(() -> new ResourceNotFoundException("InventoryItem", "itemId", pi.itemId()));
            BigDecimal lineTotal = pi.unitPrice().multiply(BigDecimal.valueOf(pi.quantity()));

            PurchaseOrderItem poi = new PurchaseOrderItem();
            poi.setPurchaseOrder(po);
            poi.setItem(item);
            poi.setQuantity(pi.quantity());
            poi.setUnitPrice(pi.unitPrice());
            poi.setTotalPrice(lineTotal);
            poItemRepository.save(poi);
            total = total.add(lineTotal);
        }
        po.setTotalAmount(total);
        po = poRepository.save(po);
        log.info("PO #{} created for vendor '{}', total={}", po.getPoId(), vendor.getVendorName(), total);
        return toPOResponse(po);
    }

    /** Receive goods from PO → updates inventory + ledger */
    @Transactional
    public void receivePO(Integer poId, User user) {
        PurchaseOrder po = poRepository.findById(poId)
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", "poId", poId));
        if (po.getStatus() == POStatus.RECEIVED) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Bad Request", "PO already received");
        }

        List<PurchaseOrderItem> items = poItemRepository.findByPurchaseOrder_PoId(poId);
        for (PurchaseOrderItem poi : items) {
            InventoryItem item = poi.getItem();
            item.setQuantityOnHand(item.getQuantityOnHand() + poi.getQuantity());
            itemRepository.save(item);
            recordLedger(item, TransactionType.PURCHASE, poi.getQuantity(), "PO", poId,
                    "Received from PO #" + poId, user.getUserId());
        }

        po.setStatus(POStatus.RECEIVED);
        po.setUpdatedBy(user.getUserId());
        poRepository.save(po);
        log.info("PO #{} received — inventory updated", poId);
    }

    // ═══════════════════════ HELPERS ═══════════════════════

    private void recordLedger(InventoryItem item, TransactionType type, int qty,
            String refType, Integer refId, String notes, Integer userId) {
        InventoryLedger entry = new InventoryLedger();
        entry.setItem(item);
        entry.setTransactionType(type);
        entry.setQuantity(qty);
        entry.setBalanceAfter(item.getQuantityOnHand());
        entry.setReferenceType(refType);
        entry.setReferenceId(refId);
        entry.setNotes(notes);
        entry.setCreatedBy(userId);
        ledgerRepository.save(entry);
    }

    private BaithakRequest findRequestOrThrow(Integer id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request", "requestId", id));
    }

    private RequestResponse toRequestResponse(BaithakRequest r) {
        List<RequestItemResponse> items = requestItemRepository.findByRequest_RequestId(r.getRequestId())
                .stream().map(CommerceService::toRequestItemResponse).collect(Collectors.toList());
        Sadsya s = r.getRaisedBySadsya();
        return new RequestResponse(r.getRequestId(), r.getBaithak().getBaithakId(), r.getBaithak().getBaithakName(),
                s.getSadsyaId(), s.getUser().getFirstName() + " " + s.getUser().getLastName(),
                r.getStatus(), r.getRemarks(), items, r.getCreatedAt());
    }

    // ── Static mappers ──

    private static VendorResponse toVendorResponse(Vendor v) {
        return new VendorResponse(v.getVendorId(), v.getVendorName(), v.getContactPerson(),
                v.getEmail(), v.getMobile(), v.getAddress(), v.getIsActive());
    }

    private static InventoryItemResponse toItemResponse(InventoryItem i) {
        return new InventoryItemResponse(i.getItemId(), i.getItemName(), i.getItemCode(), i.getItemType(),
                i.getCategory(), i.getUnit(), i.getSadsyaPrice(), i.getVendorPrice(), i.getQuantityOnHand(),
                i.getReorderLevel(), i.getVendor() != null ? i.getVendor().getVendorId() : null,
                i.getVendor() != null ? i.getVendor().getVendorName() : null,
                i.getRequiresAdvance(), i.getAdvancePercentage(), i.getIsActive());
    }

    private static RequestItemResponse toRequestItemResponse(BaithakRequestItem ri) {
        return new RequestItemResponse(ri.getRequestItemId(), ri.getItem().getItemId(), ri.getItem().getItemName(),
                ri.getRequestedQuantity(), ri.getAllocatedQuantity(), ri.getDeliveredQuantity(),
                ri.getVendorStatus(), ri.getStatus());
    }

    private static PurchaseOrderResponse toPOResponse(PurchaseOrder po) {
        return new PurchaseOrderResponse(po.getPoId(), po.getVendor().getVendorId(), po.getVendor().getVendorName(),
                po.getStatus(), po.getTotalAmount(), po.getOrderDate(), po.getExpectedDeliveryDate(), po.getRemarks());
    }
}
