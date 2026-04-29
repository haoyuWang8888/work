package com.why.work.repository;

import com.why.work.entity.UserAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByAccount(String account);

    Optional<UserAccount> findByAuthToken(String authToken);
}
