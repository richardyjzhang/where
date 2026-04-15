package com.zhangrichard.where.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "site_config")
public class SiteConfig {

    public static final long SINGLE_ID = 1L;

    @Id
    private Long id = SINGLE_ID;

    @Column(name = "login_bg")
    private String loginBg;

    @Column(name = "login_icon")
    private String loginIcon;

    @Column(name = "company_icon")
    private String companyIcon;

    @Column(name = "system_name")
    private String systemName;

    @JsonIgnore
    @Column(name = "ai_api_key", length = 512)
    private String aiApiKey;

    @Column(name = "ai_model")
    private String aiModel;
}
