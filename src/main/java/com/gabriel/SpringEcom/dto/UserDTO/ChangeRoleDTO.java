package com.gabriel.SpringEcom.dto.UserDTO;

import com.gabriel.SpringEcom.model.enums.Role;

public record ChangeRoleDTO(
        Role newRole
) {}
