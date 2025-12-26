package com.billmint.app.controller;

import com.billmint.app.dto.AddMembersRequest;
import com.billmint.app.dto.GroupCreateRequest;
import com.billmint.app.dto.GroupResponse;
import com.billmint.app.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) { this.groupService = groupService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse create(@Valid @RequestBody GroupCreateRequest req) {
        return GroupResponse.from(groupService.create(req));
    }

    @GetMapping("/{groupId}")
    public GroupResponse get(@PathVariable String groupId) {
        return GroupResponse.from(groupService.get(groupId));
    }

    @GetMapping
    public List<GroupResponse> list() {
        return groupService.list().stream().map(GroupResponse::from).toList();
    }

    @PostMapping("/{groupId}/members")
    public GroupResponse addMembers(@PathVariable String groupId,
                                    @Valid @RequestBody AddMembersRequest req) {
        return GroupResponse.from(groupService.addMembers(groupId, req));
    }
}
