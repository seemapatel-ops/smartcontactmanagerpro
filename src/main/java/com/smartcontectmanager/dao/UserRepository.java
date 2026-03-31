package com.smartcontectmanager.dao;  // <- check this is your package

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartcontectmanager.entities.Users;

public interface UserRepository extends JpaRepository<Users, Integer> {
	//Users findByUserName(String userName);
	Users findByEmail(String email);

	@Query("SELECT u FROM Users u WHERE u.email = :email") // Make sure entity name is 'Users'
	Users getUserByUserName(@Param("email") String email);


}