package com.employee.employee_managment.controller;

import com.employee.employee_managment.dto.MessageResponse;
import com.employee.employee_managment.dto.PayrollGenerateAllRequest;
import com.employee.employee_managment.dto.PayrollGenerateRequest;
import com.employee.employee_managment.dto.PayrollGenerationResult;
import com.employee.employee_managment.dto.PayrollResponse;
import com.employee.employee_managment.dto.PayrollStatusRequest;
import com.employee.employee_managment.dto.PayslipResponse;
import com.employee.employee_managment.entity.PaymentStatus;
import com.employee.employee_managment.service.PayrollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;

    @GetMapping
    public Page<PayrollResponse> findPage(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "payYear") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return payrollService.findPage(month, year, status, departmentId, employeeId, q,
                page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public PayrollResponse findById(@PathVariable Long id) {
        return payrollService.findById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<PayrollResponse> findByEmployee(@PathVariable Long employeeId) {
        return payrollService.findByEmployee(employeeId);
    }

    @GetMapping("/monthly")
    public List<PayrollResponse> findByMonth(@RequestParam int year, @RequestParam int month) {
        return payrollService.findByMonth(year, month);
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public PayrollResponse generate(@Valid @RequestBody PayrollGenerateRequest request) {
        return payrollService.generate(request);
    }

    @PostMapping("/generate-all")
    public PayrollGenerationResult generateAll(@Valid @RequestBody PayrollGenerateAllRequest request) {
        return payrollService.generateAll(request);
    }

    @PutMapping("/{id}/status")
    public PayrollResponse updateStatus(@PathVariable Long id,
                                        @Valid @RequestBody PayrollStatusRequest request) {
        return payrollService.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        payrollService.delete(id);
        return new MessageResponse("Payroll record deleted successfully");
    }

    @GetMapping("/{id}/payslip")
    public PayslipResponse getPayslip(@PathVariable Long id) {
        return payrollService.getPayslip(id);
    }

    @GetMapping("/{id}/payslip/pdf")
    public ResponseEntity<byte[]> downloadPayslip(@PathVariable Long id) {
        PayslipResponse slip = payrollService.getPayslip(id);
        byte[] pdf = payrollService.getPayslipPdf(id);
        String filename = "payslip-" + slip.employeeCode() + "-" + slip.payYear() + "-"
                + String.format("%02d", slip.payMonth()) + ".pdf";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8).build());
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
}
