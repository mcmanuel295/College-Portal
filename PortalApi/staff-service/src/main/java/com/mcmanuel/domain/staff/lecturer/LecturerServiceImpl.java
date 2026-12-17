package com.mcmanuel.domain.staff.lecturer;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.mcmanuel.client.CourseClient;
import com.mcmanuel.domain.staff.AwsService;
import com.mcmanuel.domain.staff.JwtService;
import com.mcmanuel.domain.staff.Staff;
import com.mcmanuel.domain.staff.StaffServiceImpl;
import com.mcmanuel.domain.staff.non_teaching.NonTeachingRepository;
import com.mcmanuel.enums.Department;
import com.mcmanuel.enums.Status;
import com.mcmanuel.pojo.Grade;
import com.mcmanuel.domain.token.TokenService;
import com.mcmanuel.email.EmailService;
import com.mcmanuel.enums.Role;
import com.mcmanuel.exception.StaffNotFoundException;
import com.mcmanuel.exception.DepartmentNotFoundException;
<<<<<<< HEAD
import com.mcmanuel.pojo.LecturerCourseUpdate;
=======
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
import com.mcmanuel.pojo.RegisterRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
<<<<<<< HEAD
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
=======
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class LecturerServiceImpl extends StaffServiceImpl<LecturerDto> implements LecturerService {
    private final LecturerRepository lecturerRepo;
    private final CourseClient courseClient;
    private final PasswordEncoder passwordEncoder;
    private final AwsService awsService;
    private final NonTeachingRepository nonTeachingRepo;
    private final Client client;


    public LecturerServiceImpl(EmailService emailService, TokenService tokenService, CourseClient courseClient,
                               JwtService jwtService, AuthenticationManager manager, LecturerRepository lecturerRepo, PasswordEncoder passwordEncoder, AwsService awsService, NonTeachingRepository nonTeachingRepo, Client client) {
        super(jwtService, manager, emailService, tokenService, lecturerRepo, nonTeachingRepo);
        this.courseClient = courseClient;
        this.lecturerRepo = lecturerRepo;
        this.passwordEncoder = passwordEncoder;
        this.awsService = awsService;
        this.nonTeachingRepo = nonTeachingRepo;
        this.client = client;
    }



    @Transactional(rollbackFor = Exception.class)
    @Override
    public LecturerDto registerStaff(String email, RegisterRequest request) {
        try{
            if (!request.getCreatePassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Password mismatch");
        }

            if(request.getStatus() == Status.TEACHING){
            String photoName = request.getLastname()+"_"+request.getFirstname()+"_passport";


            Lecturer lecturer = Lecturer.builder()
                    .staffId(generateStaffId(request.getDepartment().name()))
                    .email(email)
                    .roles(new ArrayList<>())
                    .phoneNumber(request.getPhoneNumber())
                    .dateCreated(LocalDateTime.now())
                    .department(request.getDepartment())
                    .build();


//            todo
//            if (assessPhoto(request.getFile())){
//                lecturer.setImageUrl(awsService.uploadPhoto(photoName,request.getFile()));
//            }
//            else throw new RuntimeException("Invalid photo");

            lecturer.setImageUrl(photoName);
            lecturer.setRoles(List.of(Role.LECTURER));
            lecturer.setFirstname(request.getFirstname());
            lecturer.setLastname(request.getLastname());
            lecturer.setPassword(passwordEncoder.encode(request.getConfirmPassword()));
            lecturer.setEnabled(true);

            return Mapper.toDto(lecturerRepo.save(lecturer));
        }
            else throw new RuntimeException("Invalid Staff Status");
        }
        catch (Exception ex){
            throw new RuntimeException(ex);
        }
    }

    private String generateStaffId(String department) {
//        CSC0805008
        if ( Arrays.stream(Department.values()).noneMatch(dept ->
                dept.name().equalsIgnoreCase(department))) {
            throw new DepartmentNotFoundException("Department "+department+" Not Found");
        }

        Department verifiedDepartment = Department.valueOf(department);
        String end ;

        getStaffList(department).forEach(System.out::println);
        int last_index = Integer.parseInt(getStaffList(department).isEmpty()?"00": getStaffList(department).getLast().substring(7));
        if(last_index <=9) {
            end = "00"+(last_index+1);
        }
        else if (last_index <=99) {
            end = "0"+(last_index+1);
        }
        else end = String.valueOf(last_index+1);

        return verifiedDepartment.getCode()+verifiedDepartment.getFaculty().getCode()+verifiedDepartment.getNumber()+end;
    }

    private boolean assessPhoto(MultipartFile photo){
        try {
            byte [] bytes = photo.getBytes();
            GenerateContentResponse response;

            Content content = Content.fromParts(
                    Part.fromBytes(bytes,"image/jpeg"),
                    Part.fromText("Does this photo fit for a passport, on a scale of 1-10, give the integer value only")
            );

            response= client.models.generateContent("gemini-3.8-flash", content, null);
//            return Integer.parseInt(Objects.requireNonNull(response.text()).trim()) > 5;
            return true;
        }
        catch (NumberFormatException | IOException ex){
            throw new NumberFormatException("Invalid pictorial response");
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public LecturerDto findStaffByStaffId(String staffId) {
        return Mapper.toDto(
                (Lecturer) lecturerRepo.findByStaffId(staffId).orElseThrow(()-> new StaffNotFoundException("Lecturer Not Found"))
        );
    }


    @Override
    public LecturerDto findStaffByEmail(String email) {
        return Mapper.toDto(
                (Lecturer) lecturerRepo.findByEmail(email).orElseThrow(()-> new StaffNotFoundException("Lecturer Not Found"))
        );
    }

    @Override
    public List<LecturerDto> getAllStaffs(int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo,pageSize, Sort.by("staffId"));
        return lecturerRepo.findAll(pageable).stream()
                .map(Mapper::toDto)
                .toList();
    }

    @Override
    public LecturerDto updateBio(String staffId, String email,String phoneNumber) {
        Lecturer lecturer= (Lecturer) lecturerRepo.findByStaffId(staffId).orElseThrow(()-> new StaffNotFoundException("Lecturer Not Found"));
        lecturer.setEmail(email);
        lecturer.setPhoneNumber(phoneNumber);
        return Mapper.toDto(lecturerRepo.save(lecturer));
    }

    @Override
    public boolean deleteStaff(String staffNumber) {
        Lecturer lecturer = (Lecturer) lecturerRepo.findByStaffId(staffNumber).orElseThrow(()-> new StaffNotFoundException("Lecturer Not Found"));
        lecturerRepo.delete(lecturer);
        return true;
    }

    @Override
    public List<String> getStaffList(String department) {

        if ( Arrays.stream(Department.values()).noneMatch(dept ->
                dept.name().equalsIgnoreCase(department))) {
            throw new DepartmentNotFoundException("Department "+department+" Not Found");
        }

        return lecturerRepo.findAll().stream()
                .filter(lecturer -> lecturer.getDepartment().equals(Department.valueOf(department)))
                .map(Staff::getStaffId)
                .toList();
    }

    @Override
<<<<<<< HEAD
    public void updateLecturerCourse(String staffId, String courseCode, boolean assign) {
        Lecturer lecturer = (Lecturer)lecturerRepo.findByStaffId(staffId).orElseThrow(()->new StaffNotFoundException("Staff "+staffId+" not found"));

        if(assign){
            lecturer.getCourses().add(courseCode);
        }
        else {
            lecturer.getCourses().remove(courseCode);
        }

    }

    @Override
=======
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
    public String makeAdmin(String staffId) {
        Lecturer lecturer = (Lecturer) lecturerRepo.findByStaffId(staffId).orElseThrow(() -> new StaffNotFoundException("Lecturer with Id Not Found "+staffId));

        if (lecturer.getRoles().contains(Role.ADMIN)){
            return "Already an Admin";
        }
        lecturer.getRoles().add(Role.ADMIN);

        lecturerRepo.save(lecturer);
        return staffId+"'s role Updated to Admin";
    }

    @Override
    public String removeAdmin(String staffId) {
        Lecturer lecturer = (Lecturer) lecturerRepo.findByStaffId(staffId).orElseThrow(() -> new StaffNotFoundException("Lecturer with Id Not Found "+staffId));

        if (lecturer.getRoles().contains(Role.ADMIN)){
            return "Not an Admin";
        }
        lecturer.getRoles().add(Role.ADMIN);

        lecturerRepo.save(lecturer);
        return staffId+"'s role Updated to Admin";
    }

    @Override
    public List<String> getCourseStudents(String courseCode, int pageNo, int pageSize) {
        return courseClient.getCourseStudents(courseCode,0,10);
    }

    @Override
    public String sendNotification(String courseCode, String message) {
<<<<<<< HEAD
        return courseClient.sendCourseNotification(courseCode,message);
=======
        return courseClient.sendNotification(courseCode,message);
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
    }

    @Override
    public String sendGrade(String courseCode, Grade grade) {
        return courseClient.sendGrade(courseCode,grade);
    }

    @Override
    public String gradeStudents(String courseCode, Map<String, Double> grades) {
        return courseClient.gradeStudents(courseCode,grades);
    }

<<<<<<< HEAD
    @KafkaListener(topics = "staff-assign-topic",groupId = "${spring.kafka.consumer.group-id}")
    private void lecturerListener(@Header(KafkaHeaders.RECEIVED_KEY) String staffId, @Payload LecturerCourseUpdate lecturerCourseUpdate){
        System.out.println("staffId from kafka is "+staffId+" and "+lecturerCourseUpdate.courseCode()+" "+lecturerCourseUpdate.assign());
        updateLecturerCourse(staffId,lecturerCourseUpdate.courseCode(),lecturerCourseUpdate.assign());

    }
=======
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
}
