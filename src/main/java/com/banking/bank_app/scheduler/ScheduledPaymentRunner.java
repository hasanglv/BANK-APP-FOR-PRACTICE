package com.banking.bank_app.scheduler;

import com.banking.bank_app.dto.TransferRequest;
import com.banking.bank_app.entity.ScheduledPayment;
import com.banking.bank_app.repository.ScheduledPaymentRepository;
import com.banking.bank_app.service.TransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledPaymentRunner {

    private final ScheduledPaymentRepository scheduledPaymentRepository;
    private final TransferService transferService;

    @Scheduled(fixedRate = 60000)
    public void processDuePayments(){
        LocalDateTime now = LocalDateTime.now();
        List<ScheduledPayment> duePayments = scheduledPaymentRepository.findDuePayments(now);

        if(duePayments.isEmpty()){
            log.debug("No scheduled payments due at {}",now);
            return;
        }
        log.info("Processing {} due scheduled payments", duePayments.size());


        for (ScheduledPayment payment : duePayments) {
            processOnePayment(payment);
        }
    }

    private void processOnePayment(ScheduledPayment payment){
        try{
            String fromUsername = payment.getFromAccount().getUser().getUsername();
            String toUsername = payment.getToAccount().getUser().getUsername();

            transferService.transfer(fromUsername,new TransferRequest(toUsername,payment.getAmount()));

            payment.setLastRunAt(LocalDateTime.now());
            payment.setNextRunAt(payment.getNextRunAt().plusDays(payment.getIntervalDays()));
            scheduledPaymentRepository.save(payment);

            log.info("Scheduled payment {} processed successfully", payment.getId());

        } catch (Exception ex) {
            // ÇOX VACİB: BİR ödənişin uğursuz olması, DİGƏRLƏRİNİN icra olunmasına mane olmamalıdır.
            // Ona görə hər ödənişi ayrıca try/catch-ə alırıq.
            log.error("Scheduled payment {} failed: {}", payment.getId(), ex.getMessage(), ex);
            // Burda ödənişi "deaktiv" etmək və ya sonra yenidən cəhd etmək məntiqi əlavə oluna bilər
        }
    }
}