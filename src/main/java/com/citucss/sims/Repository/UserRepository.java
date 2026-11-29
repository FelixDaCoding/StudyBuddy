package com.citucss.sims.Repository;

import com.citucss.sims.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}