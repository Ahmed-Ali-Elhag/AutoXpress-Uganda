package com.autoxpress.app.repository;

import com.autoxpress.app.model.LoginUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoginRepository extends JpaRepository<LoginUser, Long> {

    Optional<LoginUser> findByUsername(String username);

    Optional<LoginUser> findByUsernameAndPassword(String username, String password);
}
