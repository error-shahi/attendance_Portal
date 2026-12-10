package com.bcet.attendance.model;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student extends User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String section;

    private int serialNo;

    @Column(unique = true, nullable = false)
    private String collegeRollNo;

    @Column(unique = true, nullable = false)
    private String universityRollNo;

    private String registrationNo;

    public Student() {}

    public Student(String section, int serialNo, String collegeRollNo, String universityRollNo, String registrationNo, String name) {
        super(name, collegeRollNo + "@bcet.ac.in");
        this.section = section;
        this.serialNo = serialNo;
        this.collegeRollNo = collegeRollNo;
        this.universityRollNo = universityRollNo;
        this.registrationNo = registrationNo;
    }

    @Override
    public String getRoleSummary() {
        return "Sec " + section + " | Roll: " + collegeRollNo + " | " + getName();
    }

    public Long getId() { return id; }
    public String getSection() { return section; }
    public int getSerialNo() { return serialNo; }
    public String getCollegeRollNo() { return collegeRollNo; }
    public String getUniversityRollNo() { return universityRollNo; }
    public String getRegistrationNo() { return registrationNo; }
}
