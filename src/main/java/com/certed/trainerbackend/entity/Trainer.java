
package com.certed.trainerbackend.entity;
import com.certed.trainerbackend.entity.AccountStatus;
import jakarta.persistence.*;

@Entity
@Table(
    name = "trainers",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_trainer_email",
            columnNames = "email"
        ),
        @UniqueConstraint(
            name = "uk_trainer_phone",
            columnNames = "phone"
        )
    }
)
public class Trainer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // BASIC DETAILS

    @Column(name = "name")
    private String name;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "secondary_phone")
    private String secondaryPhone;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "secondary_email")
    private String secondaryEmail;

    @Column(name = "age")
    private Integer age;

    @Column(name = "experience")
    private Integer experience;

    @Column(name = "state")
    private String state;

    @Column(name = "city")
    private String city;

    @Column(name = "pincode")
    private String pincode;

    @Column(name = "skills", length = 1000)
    private String skills;

    // NEW FIELDS FROM TRAINER REGISTER FORM

    @Column(name = "professional_type")
    private String professionalType;

    @Column(name = "subjects", length = 1000)
    private String subjects;

    @Column(name = "classes", length = 1000)
    private String classes;

    @Column(name = "education")
    private String education;

    @Column(name = "professional_summary", length = 3000)
private String professionalSummary;

@Lob
@Column(name = "experience_details", columnDefinition = "LONGTEXT")
private String experienceDetails;

@Lob
@Column(name = "education_details", columnDefinition = "LONGTEXT")
private String educationDetails;

    @Column(name = "board")
    private String board;

    @Column(name = "teaching_mode", length = 255)
    private String teachingMode;

    @Column(name = "exam_specialization", length = 1000)
    private String examSpecialization;

    // OTHER DETAILS

    @Column(name = "source")
    private String source;

    @Column(name = "rate")
    private Double rate;

    @Column(name = "remark", length = 2000)
    private String remark;

    @Column(name = "rejection_reason", length = 2000)
private String rejectionReason;

    // RESUME / FILE

    @Column(name = "resume_name", length = 255)
    private String resumeName;

    @Column(name = "resume_type", length = 255)
    private String resumeType;

    @Lob
    @Column(name = "resume_data", columnDefinition = "LONGBLOB")
    private byte[] resumeData;

    // STATUS

@Enumerated(EnumType.STRING)
@Column(name = "account_status", nullable = false)
private AccountStatus accountStatus = AccountStatus.INACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PartnerStatus status = PartnerStatus.PENDING;

    public Trainer() {
        this.status = PartnerStatus.PENDING;
    }



public AccountStatus getAccountStatus() {
    return accountStatus;
}

public void setAccountStatus(AccountStatus accountStatus) {
    this.accountStatus = accountStatus;
}

    // GETTERS AND SETTERS

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getSecondaryPhone() { return secondaryPhone; }
    public void setSecondaryPhone(String secondaryPhone) { this.secondaryPhone = secondaryPhone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSecondaryEmail() { return secondaryEmail; }
    public void setSecondaryEmail(String secondaryEmail) { this.secondaryEmail = secondaryEmail; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public Integer getExperience() { return experience; }
    public void setExperience(Integer experience) { this.experience = experience; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getProfessionalType() { return professionalType; }
    public void setProfessionalType(String professionalType) { this.professionalType = professionalType; }

    public String getSubjects() { return subjects; }
    public void setSubjects(String subjects) { this.subjects = subjects; }

    public String getClasses() { return classes; }
    public void setClasses(String classes) { this.classes = classes; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getBoard() { return board; }
    public void setBoard(String board) { this.board = board; }

    public String getTeachingMode() { return teachingMode; }
    public void setTeachingMode(String teachingMode) { this.teachingMode = teachingMode; }

    public String getExamSpecialization() { return examSpecialization; }
    public void setExamSpecialization(String examSpecialization) { this.examSpecialization = examSpecialization; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Double getRate() { return rate; }
    public void setRate(Double rate) { this.rate = rate; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getRejectionReason() {
    return rejectionReason;
}

public void setRejectionReason(String rejectionReason) {
    this.rejectionReason = rejectionReason;
}

    public String getResumeName() { return resumeName; }
    public void setResumeName(String resumeName) { this.resumeName = resumeName; }

    public String getResumeType() { return resumeType; }
    public void setResumeType(String resumeType) { this.resumeType = resumeType; }

    public byte[] getResumeData() { return resumeData; }
    public void setResumeData(byte[] resumeData) { this.resumeData = resumeData; }

    public PartnerStatus getStatus() { return status; }
    public void setStatus(PartnerStatus status) { this.status = status; }

    public String getProfessionalSummary() {
    return professionalSummary;
}

public void setProfessionalSummary(String professionalSummary) {
    this.professionalSummary = professionalSummary;
}

public String getExperienceDetails() {
    return experienceDetails;
}

public void setExperienceDetails(String experienceDetails) {
    this.experienceDetails = experienceDetails;
}

public String getEducationDetails() {
    return educationDetails;
}

public void setEducationDetails(String educationDetails) {
    this.educationDetails = educationDetails;
}
}
