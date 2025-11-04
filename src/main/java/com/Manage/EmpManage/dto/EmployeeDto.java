package com.Manage.EmpManage.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDto {
@NotNull(message="id s mandatory")
    private Long id;

    @NotBlank(message="name is mandatory")
    @Size(min=2,max=10,message = "the message should  1 to 10 character")
    private String name;

    @NotBlank(message="email is mandatory")
    private String email;

    @NotNull(message="age is mandatory")
    private Integer age;

    @NotBlank(message="gender is mandatory")
    private String gender;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }
    public void setGender(String gender) {
        this.gender = gender != null ? gender.trim() : null;
    }
}
