package com.smartcontectmanager.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smartcontectmanager.entities.Contact;

public interface ContactRepository extends JpaRepository<Contact, Integer> {

	// Get all contacts by user ID with pagination
	@Query("SELECT c FROM Contact c WHERE c.user.id = :userId")
	Page<Contact> findContactsByUser(@Param("userId") int userId, Pageable pageable);

	// Count total contacts by user ID - YEH METHOD COMPLETE HAI
	@Query("SELECT COUNT(c) FROM Contact c WHERE c.user.id = :userId")
	long countContactsByUser(@Param("userId") int userId);

	// Get favorite contacts by user ID with pagination
	@Query("SELECT c FROM Contact c WHERE c.user.id = :userId AND c.favorite = true")
	Page<Contact> findFavoriteContactsByUser(@Param("userId") int userId, Pageable pageable);

	// Count favorite contacts by user ID
	@Query("SELECT COUNT(c) FROM Contact c WHERE c.user.id = :userId AND c.favorite = true")
	int countFavoriteContactsByUser(@Param("userId") int userId);
}