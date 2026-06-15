package mth.services;

import mth.models.Users;
import mth.repository.UsersRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsersService {

    @Autowired
    private UsersRepository usersRepository;

    // SIGNUP
    public Object signup(Users user) {

        if (user.getUsername() == null || user.getUsername().isBlank()) {
            user.setUsername(user.getEmail());
        }

        user.setRole(1);

        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        Users existingUser =
                usersRepository.findByEmail(
                        user.getEmail()
                );

        if (existingUser != null) {

            return "Email already exists";
        }

        Users existingUsername =
                usersRepository.findByUsername(
                        user.getUsername()
                );

        if (existingUsername != null) {

            return "Username already exists";
        }

        usersRepository.save(user);

        return "Signup Successful";
    }

    // SIGNIN
    public Object signin(Users user) {

        String loginId =
                user.getEmail() == null || user.getEmail().isBlank()
                        ? user.getUsername()
                        : user.getEmail();

        Users existingUser =
                usersRepository.findByEmail(loginId);

        if (existingUser == null) {
            existingUser =
                    usersRepository.findByUsername(loginId);
        }

        if (existingUser == null) {
            existingUser =
                    usersRepository.findByNameIgnoreCase(loginId);
        }

        if (existingUser == null) {

            return "User not found";
        }

        if (!existingUser.getPassword()
                .equals(user.getPassword())) {

            return "Invalid Password";
        }

        return toSafeUser(existingUser);
    }

    public Object forgotPassword(Users user) {

        String loginId =
                user.getEmail() == null || user.getEmail().isBlank()
                        ? user.getUsername()
                        : user.getEmail();

        if (loginId == null || loginId.isBlank()) {
            return "Enter registered email or username";
        }

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            return "Enter a new password";
        }

        Users existingUser =
                usersRepository.findByEmail(loginId);

        if (existingUser == null) {
            existingUser =
                    usersRepository.findByUsername(loginId);
        }

        if (existingUser == null) {
            existingUser =
                    usersRepository.findByNameIgnoreCase(loginId);
        }

        if (existingUser == null) {
            return "User not found";
        }

        existingUser.setPassword(user.getPassword());
        usersRepository.save(existingUser);

        return "Password updated";
    }

    public List<Map<String, Object>> getAllUsers() {

        return usersRepository.findAll()
                .stream()
                .map(this::toSafeUser)
                .collect(Collectors.toList());
    }

    public Object getAllUsersByAdmin(Long adminUserId) {

        if (!isAdmin(adminUserId)) {
            return "Admin access required";
        }

        return getAllUsers();
    }

    public Object updateProfile(Long userId, Users profile) {

        Optional<Users> optionalUser =
                usersRepository.findById(userId);

        if (optionalUser.isEmpty()) {

            return "User not found";
        }

        Users existingUser =
                optionalUser.get();

        if (profile.getName() != null) {
            existingUser.setName(profile.getName());
        }

        if (profile.getPhone() != null) {
            existingUser.setPhone(profile.getPhone());
        }

        if (profile.getEmail() != null) {
            existingUser.setEmail(profile.getEmail());
        }

        if (profile.getUsername() != null) {
            existingUser.setUsername(profile.getUsername());
        }

        if (profile.getProfilePhoto() != null) {
            existingUser.setProfilePhoto(profile.getProfilePhoto());
        }

        if (profile.getProfileBio() != null) {
            existingUser.setProfileBio(profile.getProfileBio());
        }

        if (profile.getNotificationsEnabled() != null) {
            existingUser.setNotificationsEnabled(profile.getNotificationsEnabled());
        }

        usersRepository.save(existingUser);

        return toSafeUser(existingUser);
    }

    public Object updateUserByAdmin(Long adminUserId, Long userId, Users profile) {

        if (!isAdmin(adminUserId)) {
            return "Admin access required";
        }

        Optional<Users> optionalUser =
                usersRepository.findById(userId);

        if (optionalUser.isEmpty()) {

            return "User not found";
        }

        Users existingUser =
                optionalUser.get();

        if (profile.getName() != null) {
            existingUser.setName(profile.getName());
        }

        if (profile.getPhone() != null) {
            existingUser.setPhone(profile.getPhone());
        }

        if (profile.getEmail() != null) {
            existingUser.setEmail(profile.getEmail());
        }

        if (profile.getUsername() != null) {
            existingUser.setUsername(profile.getUsername());
        }

        if (profile.getRole() != null) {
            boolean promotingToAdmin =
                    profile.getRole() == 2 && (existingUser.getRole() == null || existingUser.getRole() != 2);
            boolean removingOnlyAdmin =
                    profile.getRole() != 2 && existingUser.getRole() != null && existingUser.getRole() == 2
                            && usersRepository.countByRole(2) <= 1;

            if (promotingToAdmin && usersRepository.countByRole(2) > 0) {
                return "Only one admin account is allowed";
            }

            if (removingOnlyAdmin) {
                return "At least one admin account is required";
            }

            existingUser.setRole(profile.getRole());
        }

        if (profile.getStatus() != null) {
            existingUser.setStatus(profile.getStatus());
        }

        if (profile.getProfilePhoto() != null) {
            existingUser.setProfilePhoto(profile.getProfilePhoto());
        }

        if (profile.getProfileBio() != null) {
            existingUser.setProfileBio(profile.getProfileBio());
        }

        if (profile.getNotificationsEnabled() != null) {
            existingUser.setNotificationsEnabled(profile.getNotificationsEnabled());
        }

        usersRepository.save(existingUser);

        return toSafeUser(existingUser);
    }

    private boolean isAdmin(Long adminUserId) {

        if (adminUserId == null) {
            return false;
        }

        Optional<Users> optionalUser =
                usersRepository.findById(adminUserId);

        return optionalUser.isPresent()
                && optionalUser.get().getRole() != null
                && optionalUser.get().getRole() == 2
                && (optionalUser.get().getStatus() == null || optionalUser.get().getStatus() == 1);
    }

    private Map<String, Object> toSafeUser(Users user) {

        return Map.of(
                "userId", user.getUserId(),
                "username", user.getUsername() == null ? "" : user.getUsername(),
                "name", user.getName() == null ? "" : user.getName(),
                "phone", user.getPhone() == null ? "" : user.getPhone(),
                "email", user.getEmail() == null ? "" : user.getEmail(),
                "role", user.getRole() == null ? 1 : user.getRole(),
                "status", user.getStatus() == null ? 1 : user.getStatus(),
                "profilePhoto", user.getProfilePhoto() == null ? "" : user.getProfilePhoto(),
                "profileBio", user.getProfileBio() == null ? "" : user.getProfileBio(),
                "notificationsEnabled", user.getNotificationsEnabled() != null && user.getNotificationsEnabled()
        );
    }
}
