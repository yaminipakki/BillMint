package com.billmint.app.service;

import com.billmint.app.dto.AddMembersRequest;
import com.billmint.app.dto.GroupCreateRequest;
import com.billmint.app.exception.BadRequestException;
import com.billmint.app.exception.NotFoundException;
import com.billmint.app.model.Group;
import com.billmint.app.repository.GroupRepository;
import com.billmint.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public GroupService(GroupRepository groupRepository, UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    public Group create(GroupCreateRequest req) {
        String id = (req.getId() == null || req.getId().isBlank()) ? UUID.randomUUID().toString() : req.getId().trim();
        if (groupRepository.existsById(id)) {
            throw new BadRequestException("Group already exists: " + id);
        }
        return groupRepository.save(new Group(id, req.getName().trim()));
    }

    public Group get(String groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found: " + groupId));
    }

    public List<Group> list() {
        return groupRepository.findAll();
    }

    public Group addMembers(String groupId, AddMembersRequest req) {
        Group g = get(groupId);

        for (String userId : req.getUserIds()) {
            if (!userRepository.existsById(userId)) {
                throw new BadRequestException("User does not exist: " + userId);
            }
        }
        for (String userId : req.getUserIds()) {
            g.addMember(userId);
        }
        return groupRepository.save(g);
    }
}
