package br.com.codeborges.todolist.user;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.favre.lib.crypto.bcrypt.BCrypt;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("")
    public ResponseEntity<Object> postMethodName(@RequestBody UserModel userModel) {
        var userExists = this.userRepository.findByUsername(userModel.getUsername());

        // Verify user exists
        if (userExists != null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("User alredy exists");
        }

        // generate and transform token in base64
        var password = userModel.getPassword();
        var passwordHashed = BCrypt.withDefaults().hashToString(12, password.toCharArray());
        var token = userModel.getUsername() + ":" + passwordHashed;
        var tokenBase64 = Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));

        // set password hash and save user
        userModel.setPassword(passwordHashed);
        var savedUser = this.userRepository.save(userModel);

        // get user transform in new structure
        var user = new UserResponseDTO(savedUser, tokenBase64);

        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

}
