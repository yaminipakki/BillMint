package com.billmint.app.service;

import com.billmint.app.dto.ExpenseCreateRequest;
import com.billmint.app.dto.ExpenseUpdateRequest;
import com.billmint.app.exception.BadRequestException;
import com.billmint.app.exception.NotFoundException;
import com.billmint.app.model.AuditLog;
import com.billmint.app.model.Expense;
import com.billmint.app.model.Group;
import com.billmint.app.repository.AuditLogRepository;
import com.billmint.app.repository.ExpenseRepository;
import com.billmint.app.repository.GroupRepository;
import com.billmint.app.repository.UserRepository;
import com.billmint.app.security.AuthContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ExpenseService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final AuditLogRepository auditLogRepository;

    public ExpenseService(GroupRepository groupRepository, UserRepository userRepository,
                          ExpenseRepository expenseRepository, AuditLogRepository auditLogRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.expenseRepository = expenseRepository;
        this.auditLogRepository = auditLogRepository;
    }

    public Expense createExpense(String groupId, ExpenseCreateRequest request) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found: " + groupId));

        if (!userRepository.existsById(request.getPaidByUserId())) {
            throw new BadRequestException("Payer user does not exist: " + request.getPaidByUserId());
        }
        if (!group.isMember(request.getPaidByUserId())) {
            throw new BadRequestException("Payer must be a member of the group");
        }

        for (String participantId : request.getParticipantUserIds()) {
            if (!userRepository.existsById(participantId)) {
                throw new BadRequestException("Participant user does not exist: " + participantId);
            }
            if (!group.isMember(participantId)) {
                throw new BadRequestException("All participants must be members of the group");
            }
        }

        Expense expense = new Expense(
                UUID.randomUUID().toString(),
                groupId,
                request.getAmount(),
                request.getPaidByUserId(),
                request.getParticipantUserIds(),
                request.getDescription(),
                Instant.now()
        );

        return expenseRepository.save(expense);
    }

    public Expense updateExpense(String groupId, String expenseId, ExpenseUpdateRequest request) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found: " + groupId));

        Expense expense = expenseRepository.findById(groupId, expenseId)
                .orElseThrow(() -> new NotFoundException("Expense not found: " + expenseId));

        if (expense.isDeleted()) {
            throw new BadRequestException("Cannot update a deleted expense");
        }

        String currentUserId = AuthContext.getCurrentUserId();
        List<AuditLog> auditLogs = new ArrayList<>();

        if (request.getAmount() != null && !request.getAmount().equals(expense.getAmount())) {
            BigDecimal oldAmount = expense.getAmount();
            expense.setAmount(request.getAmount());
            auditLogs.add(createAuditLog(expenseId, "UPDATE", currentUserId, "amount",
                    oldAmount.toString(), request.getAmount().toString()));
        }

        if (request.getDescription() != null && !request.getDescription().equals(expense.getDescription())) {
            String oldDescription = expense.getDescription();
            expense.setDescription(request.getDescription());
            auditLogs.add(createAuditLog(expenseId, "UPDATE", currentUserId, "description",
                    oldDescription, request.getDescription()));
        }

        if (request.getParticipantUserIds() != null) {
            for (String participantId : request.getParticipantUserIds()) {
                if (!userRepository.existsById(participantId)) {
                    throw new BadRequestException("Participant user does not exist: " + participantId);
                }
                if (!group.isMember(participantId)) {
                    throw new BadRequestException("All participants must be members of the group");
                }
            }

            if (!expense.getParticipantUserIds().equals(request.getParticipantUserIds())) {
                List<String> oldParticipants = new ArrayList<>(expense.getParticipantUserIds());
                expense.setParticipantUserIds(request.getParticipantUserIds());
                auditLogs.add(createAuditLog(expenseId, "UPDATE", currentUserId, "participantUserIds",
                        oldParticipants.toString(), request.getParticipantUserIds().toString()));
            }
        }

        auditLogs.forEach(auditLogRepository::save);

        return expense;
    }

    public void deleteExpense(String groupId, String expenseId) {
        groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found: " + groupId));

        Expense expense = expenseRepository.findById(groupId, expenseId)
                .orElseThrow(() -> new NotFoundException("Expense not found: " + expenseId));

        if (expense.isDeleted()) {
            throw new BadRequestException("Expense is already deleted");
        }

        String currentUserId = AuthContext.getCurrentUserId();
        expense.setDeletedAt(Instant.now());

        AuditLog auditLog = createAuditLog(expenseId, "DELETE", currentUserId, "deletedAt",
                null, expense.getDeletedAt().toString());
        auditLogRepository.save(auditLog);
    }

    public List<Expense> listExpenses(String groupId) {
        groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found: " + groupId));
        return expenseRepository.findByGroupId(groupId).stream()
                .filter(expense -> !expense.isDeleted())
                .toList();
    }

    private AuditLog createAuditLog(String entityId, String action, String changedByUserId,
                                    String fieldName, String oldValue, String newValue) {
        return new AuditLog(
                UUID.randomUUID().toString(),
                "Expense",
                entityId,
                action,
                changedByUserId,
                fieldName,
                oldValue,
                newValue,
                Instant.now()
        );
    }
}
