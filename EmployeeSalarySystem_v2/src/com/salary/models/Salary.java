package com.salary.models;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Salary — plain Java bean that mirrors the `salaries` table.
 */
public class Salary {

    private int        id;
    private String     empId;
    private String     empName;       // from JOIN
    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal da;
    private BigDecimal ta;
    private BigDecimal medical;
    private BigDecimal bonus;
    private BigDecimal pfDeduction;
    private BigDecimal taxDeduction;
    private BigDecimal otherDeduction;
    private BigDecimal grossSalary;
    private BigDecimal netSalary;
    private String     payMonth;
    private int        payYear;
    private Date       paymentDate;
    private String     paymentStatus;
    private String     remarks;

    // ── Constructor ──────────────────────────────────────────────────────────
    public Salary() {
        BigDecimal zero = BigDecimal.ZERO;
        basicSalary = hra = da = ta = medical = bonus =
        pfDeduction = taxDeduction = otherDeduction =
        grossSalary = netSalary = zero;
    }

    // ── Computed helpers ─────────────────────────────────────────────────────
    public BigDecimal computeGross() {
        return basicSalary.add(hra).add(da).add(ta).add(medical).add(bonus);
    }

    public BigDecimal computeNet() {
        return computeGross()
               .subtract(pfDeduction)
               .subtract(taxDeduction)
               .subtract(otherDeduction);
    }

    // ── Getters / Setters ────────────────────────────────────────────────────
    public int        getId()                   { return id; }
    public void       setId(int v)              { this.id = v; }

    public String     getEmpId()                { return empId; }
    public void       setEmpId(String v)        { this.empId = v; }

    public String     getEmpName()              { return empName; }
    public void       setEmpName(String v)      { this.empName = v; }

    public BigDecimal getBasicSalary()          { return basicSalary; }
    public void       setBasicSalary(BigDecimal v){ this.basicSalary = v; }

    public BigDecimal getHra()                  { return hra; }
    public void       setHra(BigDecimal v)      { this.hra = v; }

    public BigDecimal getDa()                   { return da; }
    public void       setDa(BigDecimal v)       { this.da = v; }

    public BigDecimal getTa()                   { return ta; }
    public void       setTa(BigDecimal v)       { this.ta = v; }

    public BigDecimal getMedical()              { return medical; }
    public void       setMedical(BigDecimal v)  { this.medical = v; }

    public BigDecimal getBonus()                { return bonus; }
    public void       setBonus(BigDecimal v)    { this.bonus = v; }

    public BigDecimal getPfDeduction()          { return pfDeduction; }
    public void       setPfDeduction(BigDecimal v){ this.pfDeduction = v; }

    public BigDecimal getTaxDeduction()         { return taxDeduction; }
    public void       setTaxDeduction(BigDecimal v){ this.taxDeduction = v; }

    public BigDecimal getOtherDeduction()       { return otherDeduction; }
    public void       setOtherDeduction(BigDecimal v){ this.otherDeduction = v; }

    public BigDecimal getGrossSalary()          { return grossSalary; }
    public void       setGrossSalary(BigDecimal v){ this.grossSalary = v; }

    public BigDecimal getNetSalary()            { return netSalary; }
    public void       setNetSalary(BigDecimal v){ this.netSalary = v; }

    public String     getPayMonth()             { return payMonth; }
    public void       setPayMonth(String v)     { this.payMonth = v; }

    public int        getPayYear()              { return payYear; }
    public void       setPayYear(int v)         { this.payYear = v; }

    public Date       getPaymentDate()          { return paymentDate; }
    public void       setPaymentDate(Date v)    { this.paymentDate = v; }

    public String     getPaymentStatus()        { return paymentStatus; }
    public void       setPaymentStatus(String v){ this.paymentStatus = v; }

    public String     getRemarks()              { return remarks; }
    public void       setRemarks(String v)      { this.remarks = v; }
}
