package com.mcmanuel.pojo;

import com.mcmanuel.enums.Department;
import com.mcmanuel.enums.Faculty;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

<<<<<<< HEAD
import java.io.File;

=======
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String firstname;
    private String lastname;
    private String email;
    private String phoneNumber;
    private Faculty faculty;
    private Department department;
    private String createPassword;
    private String confirmPassword;
<<<<<<< HEAD
    private File file;
=======
    private MultipartFile file;
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
}
