package mth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import mth.models.Users;
import mth.services.UsersService;

@RestController
@RequestMapping("/user")
@CrossOrigin("*")
public class UserController {

    private final UsersService usersService;

    // Constructor Injection (recommended)
    public UserController(UsersService usersService) {
        this.usersService = usersService;
    }

    // Signup API
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Users user) {
        return ResponseEntity.ok(usersService.signup(user));
    }

    // Signin API
    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody Users user) {
        return ResponseEntity.ok(usersService.signin(user));
    }

    @PutMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Users user) {
        return ResponseEntity.ok(usersService.forgotPassword(user));
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(usersService.getAllUsers());
    }

    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllUsersByAdmin(
            @RequestHeader(value = "X-Admin-User-Id", required = false) Long adminUserId
    ) {
        return ResponseEntity.ok(usersService.getAllUsersByAdmin(adminUserId));
    }

    @PutMapping("/profile/{userId}")
    public ResponseEntity<?> updateProfile(
            @PathVariable Long userId,
            @RequestBody Users user
    ) {
        return ResponseEntity.ok(usersService.updateProfile(userId, user));
    }

    @PutMapping("/admin/{userId}")
    public ResponseEntity<?> updateUserByAdmin(
            @RequestHeader(value = "X-Admin-User-Id", required = false) Long adminUserId,
            @PathVariable Long userId,
            @RequestBody Users user
    ) {
        return ResponseEntity.ok(usersService.updateUserByAdmin(adminUserId, userId, user));
    }

    // Test API
    @GetMapping("/welcome")
    public ResponseEntity<String> welcomeNote() {
        return ResponseEntity.ok("hiiiii");
    }
    
}
