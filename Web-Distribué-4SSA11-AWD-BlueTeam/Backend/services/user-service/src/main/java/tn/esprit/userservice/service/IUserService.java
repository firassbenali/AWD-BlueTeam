package tn.esprit.userservice.service;

import tn.esprit.userservice.dto.PermisValiditeResponse;
import tn.esprit.userservice.dto.RegisterRequest;
import tn.esprit.userservice.dto.UpdateUserRequest;
import tn.esprit.userservice.dto.UserResponse;
import tn.esprit.userservice.entity.Role;

import java.time.LocalDate;
import java.util.List;

public interface IUserService {

    UserResponse register(RegisterRequest request);

    UserResponse getById(Long id);

    /** Profil de l'utilisateur connecte, retrouve par l'email de son token. */
    UserResponse getByEmail(String email);

    UserResponse update(Long id, UpdateUserRequest request);

    List<UserResponse> getAll(Role role);

    PermisValiditeResponse verifierPermis(Long clientId, LocalDate date);
}
