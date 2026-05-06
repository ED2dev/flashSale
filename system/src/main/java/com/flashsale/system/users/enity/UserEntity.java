package com.flashsale.system.users.enity;

import com.flashsale.system.common.enums.Auth_provider;
import com.flashsale.system.common.enums.RoleEnum;
import com.flashsale.system.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@NoArgsConstructor   // ← thêm cái này, Hibernate cần
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserEntity extends BaseEntity {

    @Column(name = "email")
    private String email;
    @Column(name = "password_hash")
    private String passwordHash;
    @Column(name = "full_name")
    private String full_name;
    private String phone;
    @Column(name = "avatar_url")
    private String avatar_url;
    @Enumerated(EnumType.STRING)
    private RoleEnum role;
    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider")
    private Auth_provider authProvider;
    @Column(name = "provider_id")
    private String provider_id;
    @Column(name = "is_active")
    private Boolean is_active = true;
    @Column(name = "email_verified")
    private Boolean email_verified = false;

}
