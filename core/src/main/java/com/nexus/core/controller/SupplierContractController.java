package com.nexus.core.controller;

import com.nexus.core.annotation.LogActivity;
import com.nexus.core.payload.SupplierContractDto;
import com.nexus.core.service.interfaces.SupplierContractService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/core/supplier-contracts")
@RequiredArgsConstructor
@Slf4j
@Validated
public class SupplierContractController {

    private final SupplierContractService contractService;

    @PostMapping
    @LogActivity("CREATE_SUPPLIER_CONTRACT")
    public ResponseEntity<?> createContract(@Valid @RequestBody SupplierContractDto dto) {
        return contractService.createContract(dto);
    }

    @GetMapping("/check")
    @LogActivity("CHECK_ACTIVE_CONTRACT")
    public ResponseEntity<?> checkActiveContract(@RequestParam Long retailerOrgId,
                                                 @RequestParam com.nexus.core.model.entities.SupplierContract.ContractType contractType) {
        return contractService.checkActiveContract(retailerOrgId, contractType);
    }

    @GetMapping("/{contractId}")
    @LogActivity("GET_SUPPLIER_CONTRACT")
    public ResponseEntity<?> getContractById(@PathVariable Long contractId) {
        return contractService.getContractById(contractId);
    }

    @GetMapping("/number/{contractNumber}")
    @LogActivity("GET_SUPPLIER_CONTRACT_BY_NUMBER")
    public ResponseEntity<?> getContractByNumber(@PathVariable String contractNumber) {
        return contractService.getContractByNumber(contractNumber);
    }

    @GetMapping
    @LogActivity("LIST_SUPPLIER_CONTRACTS")
    public ResponseEntity<?> getAllContracts(
            @RequestParam(required = false) SupplierContractDto.ContractStatus status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) SupplierContractDto.ContractType contractType,
            @RequestParam(required = false) LocalDate effectiveStartDate,
            @RequestParam(required = false) LocalDate effectiveEndDate,
            @RequestParam(required = false) LocalDate expiryStartDate,
            @RequestParam(required = false) LocalDate expiryEndDate,
            @RequestParam(required = false) Boolean expiringOnly,
            @RequestParam(required = false) LocalDate expiringBeforeDate,
            @RequestParam(required = false) Boolean autoRenewalOnly,
            @RequestParam(required = false) LocalDate autoRenewalBeforeDate,
            @PageableDefault(size = 20) Pageable pageable) {
        return contractService.getAllContracts(
                status, supplierId, contractType,
                effectiveStartDate, effectiveEndDate,
                expiryStartDate, expiryEndDate,
                expiringOnly, expiringBeforeDate,
                autoRenewalOnly, autoRenewalBeforeDate,
                pageable);
    }

    @GetMapping("/expiring")
    @LogActivity("GET_EXPIRING_CONTRACTS")
    public ResponseEntity<?> getExpiringContracts(
            @RequestParam LocalDate beforeDate) {
        return contractService.getExpiringContracts(beforeDate);
    }

    @GetMapping("/auto-renewal")
    @LogActivity("GET_AUTO_RENEWAL_CONTRACTS")
    public ResponseEntity<?> getAutoRenewalContracts(
            @RequestParam LocalDate beforeDate) {
        return contractService.getAutoRenewalContracts(beforeDate);
    }

    @GetMapping("/active-by-supplier/{supplierId}")
    @LogActivity("GET_ACTIVE_CONTRACT_BY_SUPPLIER")
    public ResponseEntity<?> getActiveContractBySupplierAndDate(
            @PathVariable Long supplierId,
            @RequestParam LocalDate date) {
        return contractService.getActiveContractBySupplierAndDate(supplierId, date);
    }

    @GetMapping("/summary")
    @LogActivity("GET_CONTRACT_SUMMARY")
    public ResponseEntity<?> getContractSummary() {
        return contractService.getContractSummary();
    }

    @PutMapping("/{contractId}")
    @LogActivity("UPDATE_SUPPLIER_CONTRACT")
    public ResponseEntity<?> updateContract(
            @PathVariable Long contractId,
            @Valid @RequestBody SupplierContractDto dto) {
        return contractService.updateContract(contractId, dto);
    }

    @PutMapping("/{contractId}/status")
    @LogActivity("UPDATE_SUPPLIER_CONTRACT_STATUS")
    public ResponseEntity<?> updateContractStatus(
            @PathVariable Long contractId,
            @RequestParam SupplierContractDto.ContractStatus status,
            @RequestParam(required = false) String reason) {
        return contractService.updateContractStatus(contractId, status, reason);
    }

    @PostMapping("/{contractId}/documents")
    @LogActivity("UPLOAD_CONTRACT_DOCUMENT")
    public ResponseEntity<?> uploadContractDocument(
            @PathVariable Long contractId,
            @RequestParam MultipartFile file,
            @RequestParam String documentName,
            @RequestParam(required = false) String remarks,
            @RequestHeader(value = "Authorization", required = false) String authToken) {
        return contractService.uploadContractDocument(contractId, file, documentName, remarks, authToken);
    }

    @GetMapping("/{contractId}/documents")
    @LogActivity("GET_CONTRACT_DOCUMENT")
    public ResponseEntity<?> getContractDocument(
            @PathVariable Long contractId,
            @RequestHeader(value = "Authorization", required = false) String authToken) {
        return contractService.getContractDocument(contractId, authToken);
    }

    @DeleteMapping("/{contractId}/documents")
    @LogActivity("DELETE_CONTRACT_DOCUMENT")
    public ResponseEntity<?> deleteContractDocument(
            @PathVariable Long contractId,
            @RequestHeader(value = "Authorization", required = false) String authToken) {
        return contractService.deleteContractDocument(contractId, authToken);
    }

    @PostMapping("/{contractId}/document-text")
    @LogActivity("UPLOAD_CONTRACT_TEXT_DOCUMENT")
    public ResponseEntity<?> uploadContractTextDocument(
            @PathVariable Long contractId,
            @RequestBody java.util.Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String authToken) {
        return contractService.uploadContractTextDocument(
                contractId,
                body != null ? body.get("fileName") : null,
                body != null ? body.get("content") : null,
                authToken);
    }

    @GetMapping("/{contractId}/document-content")
    @LogActivity("GET_CONTRACT_DOCUMENT_CONTENT")
    public ResponseEntity<?> getContractDocumentContent(
            @PathVariable Long contractId,
            @RequestHeader(value = "Authorization", required = false) String authToken) {
        return contractService.getContractDocumentContent(contractId, authToken);
    }

    @PostMapping("/{contractId}/approve")
    @LogActivity("APPROVE_SUPPLIER_CONTRACT")
    public ResponseEntity<?> approveContract(
            @PathVariable Long contractId,
            @RequestParam String approvedBy) {
        return contractService.approveContract(contractId, approvedBy);
    }

    @PostMapping("/{contractId}/reject")
    @LogActivity("REJECT_SUPPLIER_CONTRACT")
    public ResponseEntity<?> rejectContract(
            @PathVariable Long contractId,
            @RequestParam String rejectionReason) {
        return contractService.rejectContract(contractId, rejectionReason);
    }

    @PostMapping("/{contractId}/terminate")
    @LogActivity("TERMINATE_SUPPLIER_CONTRACT")
    public ResponseEntity<?> terminateContract(
            @PathVariable Long contractId,
            @RequestParam String reason) {
        return contractService.terminateContract(contractId, reason);
    }

    @PostMapping("/{contractId}/suspend")
    @LogActivity("SUSPEND_SUPPLIER_CONTRACT")
    public ResponseEntity<?> suspendContract(
            @PathVariable Long contractId,
            @RequestParam String reason) {
        return contractService.suspendContract(contractId, reason);
    }

    @PostMapping("/{contractId}/renew")
    @LogActivity("RENEW_SUPPLIER_CONTRACT")
    public ResponseEntity<?> renewContract(
            @PathVariable Long contractId,
            @RequestParam LocalDate newExpiryDate) {
        return contractService.renewContract(contractId, newExpiryDate);
    }

    @DeleteMapping("/{contractId}")
    @LogActivity("DELETE_SUPPLIER_CONTRACT")
    public ResponseEntity<?> deleteContract(
            @PathVariable Long contractId) {
        return contractService.deleteContract(contractId);
    }

    // Supplier-side (countersign) endpoints: scoped to contracts shared with
    // the caller's supplier org.
    @GetMapping("/by-supplier")
    @LogActivity("LIST_SUPPLIER_CONTRACTS_FOR_SUPPLIER")
    public ResponseEntity<?> getSupplierContracts(
            @PageableDefault(size = 20) Pageable pageable) {
        return contractService.getSupplierContracts(pageable);
    }

    @GetMapping("/by-supplier/{contractId}")
    @LogActivity("GET_SUPPLIER_CONTRACT_FOR_SUPPLIER")
    public ResponseEntity<?> getSupplierContractById(
            @PathVariable Long contractId) {
        return contractService.getSupplierContractById(contractId);
    }

    @PostMapping("/by-supplier/{contractId}/approve")
    @LogActivity("APPROVE_SUPPLIER_CONTRACT_BY_SUPPLIER")
    public ResponseEntity<?> approveSupplierContract(
            @PathVariable Long contractId,
            @RequestParam(required = false) String decidedBy) {
        return contractService.approveSupplierContract(contractId, decidedBy);
    }

    @PostMapping("/by-supplier/{contractId}/reject")
    @LogActivity("REJECT_SUPPLIER_CONTRACT_BY_SUPPLIER")
    public ResponseEntity<?> rejectSupplierContract(
            @PathVariable Long contractId,
            @RequestParam String comments,
            @RequestParam(required = false) String decidedBy) {
        return contractService.rejectSupplierContract(contractId, comments, decidedBy);
    }

    @PostMapping("/by-supplier/{contractId}/request-amendments")
    @LogActivity("REQUEST_SUPPLIER_CONTRACT_AMENDMENTS")
    public ResponseEntity<?> requestSupplierContractAmendments(
            @PathVariable Long contractId,
            @RequestParam String comments,
            @RequestParam(required = false) String decidedBy) {
        return contractService.requestSupplierContractAmendments(contractId, comments, decidedBy);
    }

    @GetMapping("/by-supplier/{contractId}/document-content")
    @LogActivity("GET_SUPPLIER_CONTRACT_DOCUMENT_FOR_SUPPLIER")
    public ResponseEntity<?> getSupplierContractDocumentContent(
            @PathVariable Long contractId,
            @RequestHeader(value = "Authorization", required = false) String authToken) {
        return contractService.getSupplierContractDocumentContent(contractId, authToken);
    }
}