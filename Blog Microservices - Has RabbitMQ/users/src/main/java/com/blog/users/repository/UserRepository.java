package com.blog.users.repository;

import com.blog.users.model.BlogUsers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<BlogUsers,Long> {
    BlogUsers findByUsername(String username);
}
