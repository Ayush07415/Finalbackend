//package com.example.demo.Controller;
//
//import java.util.HashMap;
//import java.util.Map;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.example.demo.Model.MyAppUser;
//import com.example.demo.Model.MyAppUserRepository;
//
//@RestController
//public class RegistrationController {
//
//    @Autowired
//    private MyAppUserRepository myAppUserRepository;
//
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//
//    @PostMapping(value = "/req/signup", consumes = "application/json", produces = "application/json")
//    public ResponseEntity<Map<String, String>> createUser(@RequestBody MyAppUser user) {
//
//        // Log incoming user data to backend terminal
//        System.out.println("Received user data from frontend:");
//        System.out.println("Email: " + user.getEmail());
//        System.out.println("Username: " + user.getUsername());
//        // You can add more fields if needed
//        System.out.println("Raw Password: " + user.getPassword());
//
//        Map<String, String> response = new HashMap<>();
//
//        // Check if user already exists
//        MyAppUser existingUser = myAppUserRepository.findByEmail(user.getEmail());
//
//        if (existingUser != null) {
//            if (existingUser.isVerified()) {
//                response.put("message", "User already exists and verified.");
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//            } else {
//                // Without email verification, just inform user exists but not verified
//                response.put("message", "User already exists but not verified. Please contact support.");
//                return ResponseEntity.ok(response);
//            }
//        }
//
//        // Encode password before saving
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//
//        // Directly mark user as verified since email verification is bypassed
//        user.setVerified(true);
//        user.setVerificationToken(null);
//
//        try {
//            myAppUserRepository.save(user);
//        } catch (Exception e) {
//            e.printStackTrace();
//            response.put("message", "Failed to save user. Try again.");
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//
//        response.put("message", "Registration successful! No email verification required.");
//        return ResponseEntity.ok(response);
//    }
//}


 package com.example.demo.Controller;

 import java.util.HashMap;
 import java.util.Map;
 import java.util.Optional;

 import org.springframework.beans.factory.annotation.Autowired;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.ResponseEntity;
 import org.springframework.security.crypto.password.PasswordEncoder;
 import org.springframework.web.bind.annotation.PostMapping;
 import org.springframework.web.bind.annotation.RequestBody;
 import org.springframework.web.bind.annotation.RestController;

 import com.example.demo.Model.MyAppUser;
 import com.example.demo.Model.MyAppUserRepository;

 @RestController
 public class RegistrationController {

     @Autowired
     private MyAppUserRepository myAppUserRepository;

     @Autowired
     private PasswordEncoder passwordEncoder;

     // -------------------- SIGNUP --------------------
     @PostMapping(value = "/req/signup", consumes = "application/json", produces = "application/json")
     public ResponseEntity<Map<String, String>> createUser(@RequestBody MyAppUser user) {

         System.out.println("Received signup request: " + user.getUsername());

         Map<String, String> response = new HashMap<>();

         // Check if user already exists
         Optional<MyAppUser> existingUserOpt = myAppUserRepository.findByUsername(user.getUsername());
         if (existingUserOpt.isPresent()) {
             response.put("message", "User already exists.");
             return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
         }

         // Encode password before saving
         user.setPassword(passwordEncoder.encode(user.getPassword()));

         // Mark user as verified (since no email verification here)
         user.setVerified(true);
         user.setVerificationToken(null);

         try {
             myAppUserRepository.save(user);
         } catch (Exception e) {
             e.printStackTrace();
             response.put("message", "Failed to save user. Try again.");
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
         }

         response.put("message", "Registration successful!");
         return ResponseEntity.ok(response);
     }

     // -------------------- LOGIN --------------------
     @PostMapping(value = "/req/login", consumes = "application/json", produces = "application/json")
     public ResponseEntity<Map<String, String>> loginUser(@RequestBody MyAppUser loginRequest) {

         System.out.println("Received login request: " + loginRequest.getUsername());

         Map<String, String> response = new HashMap<>();

         // 1. Find user by username
         Optional<MyAppUser> userOpt = myAppUserRepository.findByUsername(loginRequest.getUsername());
         if (userOpt.isEmpty()) {
             response.put("message", "User not found.");
             return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
         }

         MyAppUser user = userOpt.get();

         // 2. Verify password
         if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
             response.put("message", "Invalid password.");
             return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
         }

         // 3. Check verification status
         if (!user.isVerified()) {
             response.put("message", "User not verified.");
             return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
         }

         // 4. Success
         response.put("message", "Login successful!");
         response.put("username", user.getUsername()); // Only return username

         return ResponseEntity.ok(response);
     }
 }

//package com.example.demo.Controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.example.demo.Model.MyAppUser;
//import com.example.demo.Model.MyAppUserRepository;
//
//@RestController
//public class RegistrationController {
//
//    @Autowired
//    private MyAppUserRepository myAppUserRepository;
//
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//
//    @PostMapping(value = "/req/signup", consumes = "application/json")
//    public ResponseEntity<String> createUser(@RequestBody MyAppUser user) {
//
//        // Check if user already exists
//        MyAppUser existingAppUser = myAppUserRepository.findByEmail(user.getEmail());
//
//        if (existingAppUser != null) {
//            return new ResponseEntity<>("User already exists.", HttpStatus.BAD_REQUEST);
//        }
//
//        // Encode password before saving
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//
//        // Directly mark user as verified (no email verification required)
//        user.setVerified(true);
//
//        // No need for verification token
//       // user.setVerficationToken(null);
//
//        // Save user to DB
//        myAppUserRepository.save(user);
//
//        return new ResponseEntity<>("Registration successful! You can now log in.", HttpStatus.OK);
//    }
//}

//package com.example.demo.Controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.example.demo.Model.MyAppUser;
//import com.example.demo.Model.MyAppUserRepository;
//
//@RestController
//public class RegistrationController {
//
//    @Autowired
//    private MyAppUserRepository myAppUserRepository;
//
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//
//    // ✅ SIGNUP
//    @PostMapping(value = "/req/signup", consumes = "application/json")
//    public ResponseEntity<String> createUser(@RequestBody MyAppUser user) {
//
//        MyAppUser existingAppUser = myAppUserRepository.findByEmail(user.getEmail());
//
//        if (existingAppUser != null) {
//            return new ResponseEntity<>("User already exists.", HttpStatus.BAD_REQUEST);
//        }
//
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//        user.setVerified(true); // bypass email verification
//        myAppUserRepository.save(user);
//
//        return new ResponseEntity<>("Registration successful! You can now log in.", HttpStatus.OK);
//    }
//
//    // ✅ LOGIN (at /req/login)
//    @PostMapping(value = "/req/login", consumes = "application/json")
//    public ResponseEntity<String> loginUser(@RequestBody MyAppUser loginRequest) {
//        MyAppUser existingAppUser = myAppUserRepository.findByEmail(loginRequest.getEmail());
//
//        if (existingAppUser == null) {
//            return new ResponseEntity<>("User not found", HttpStatus.UNAUTHORIZED);
//        }
//
//        if (!passwordEncoder.matches(loginRequest.getPassword(), existingAppUser.getPassword())) {
//            return new ResponseEntity<>("Invalid password", HttpStatus.UNAUTHORIZED);
//        }
//
//        if (!existingAppUser.isVerified()) {
//            return new ResponseEntity<>("User not verified", HttpStatus.FORBIDDEN);
//        }
//
//        return new ResponseEntity<>("Login successful!", HttpStatus.OK);
//    }
//}

