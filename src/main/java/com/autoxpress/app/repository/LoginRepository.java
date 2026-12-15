package com.autoxpress.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autoxpress.app.model.LoginUser;

public interface LoginRepository extends JpaRepository<LoginUser, Long> {

}
