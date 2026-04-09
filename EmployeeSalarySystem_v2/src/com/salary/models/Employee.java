package com.salary.models;

import java.sql.Date;

/**
 * Employee — plain Java bean that mirrors the `employees` table.
 */
public class Employee {

    private int    id;
    private String empId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gender;
    private Date   dateOfBirth;
    private String address;
    private int    deptId;
    private String deptName;      // from JOIN
    private String jobRole;
    private int    experienceYears;
    private Date   dateJoined;
    private String status;

    // ── Constructors ─────────────────────────────────────────────────────────
    public Employee() {}

    public Employee(String empId, String firstName, String lastName,
                    String email, String phone, String gender,
                    Date dateOfBirth, String address, int deptId,
                    String jobRole, int experienceYears,
                    Date dateJoined, String status) {
        this.empId          = empId;
        this.firstName      = firstName;
        this.lastName       = lastName;
        this.email          = email;
        this.phone          = phone;
        this.gender         = gender;
        this.dateOfBirth    = dateOfBirth;
        this.address        = address;
        this.deptId         = deptId;
        this.jobRole        = jobRole;
        this.experienceYears = experienceYears;
        this.dateJoined     = dateJoined;
        this.status         = status;
    }

    // ── Convenience ──────────────────────────────────────────────────────────
    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return empId + " - " + getFullName();
    }

    // ── Getters / Setters ────────────────────────────────────────────────────
    public int    getId()               { return id; }
    public void   setId(int id)         { this.id = id; }

    public String getEmpId()            { return empId; }
    public void   setEmpId(String v)    { this.empId = v; }

    public String getFirstName()        { return firstName; }
    public void   setFirstName(String v){ this.firstName = v; }

    public String getLastName()         { return lastName; }
    public void   setLastName(String v) { this.lastName = v; }

    public String getEmail()            { return email; }
    public void   setEmail(String v)    { this.email = v; }

    public String getPhone()            { return phone; }
    public void   setPhone(String v)    { this.phone = v; }

    public String getGender()           { return gender; }
    public void   setGender(String v)   { this.gender = v; }

    public Date   getDateOfBirth()      { return dateOfBirth; }
    public void   setDateOfBirth(Date v){ this.dateOfBirth = v; }

    public String getAddress()          { return address; }
    public void   setAddress(String v)  { this.address = v; }

    public int    getDeptId()           { return deptId; }
    public void   setDeptId(int v)      { this.deptId = v; }

    public String getDeptName()         { return deptName; }
    public void   setDeptName(String v) { this.deptName = v; }

    public String getJobRole()          { return jobRole; }
    public void   setJobRole(String v)  { this.jobRole = v; }

    public int    getExperienceYears()      { return experienceYears; }
    public void   setExperienceYears(int v) { this.experienceYears = v; }

    public Date   getDateJoined()       { return dateJoined; }
    public void   setDateJoined(Date v) { this.dateJoined = v; }

    public String getStatus()           { return status; }
    public void   setStatus(String v)   { this.status = v; }
}
