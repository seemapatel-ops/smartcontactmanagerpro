package com.smartcontectmanager.entities;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;
import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Entity
@Table(name = "USERS")
public class Users {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@NotBlank(message = "Name field is required!!")
	@Size(min = 3, max = 20, message = "min 3 and max 20 characters are allowed !!")
	private String name;

	@NotBlank(message = "Email is required!!")
	@Email(message = "Please provide a valid email address")
	@Column(unique = true)
	private String email;

	@NotBlank(message = "Password is required !!")
	@Size(min = 8, message = "Password must be at least 8 characters")
	private String password;

	private String role;
	private boolean enabled;
	private String imageUrl;

	@Column(length = 500)
	@NotBlank(message = "About cannot be empty !!")
	private String about;

	@AssertTrue(message = "❌ Please accept Terms and Conditions!") 
	private boolean agreement;

	private boolean darkMode;
	private boolean notifications;

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private List<Contact> contacts = new ArrayList<>();

	// Helper methods to manage bidirectional relationship
	public void addContact(Contact contact) {
		contacts.add(contact);
		contact.setUser(this);
	}

	public void removeContact(Contact contact) {
		contacts.remove(contact);
		contact.setUser(null);
	}

	// Constructors
	public Users() {
		super();
	}

	// Getters and Setters
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getAbout() {
		return about;
	}

	public void setAbout(String about) {
		this.about = about;
	}

	public boolean isAgreement() {
		return agreement;
	}

	public void setAgreement(boolean agreement) {
		this.agreement = agreement;
	}

	public List<Contact> getContacts() {
		return contacts;
	}

	public void setContacts(List<Contact> contacts) {
		this.contacts = contacts;
	}

	public boolean isDarkMode() {
		return darkMode;
	}

	public void setDarkMode(boolean darkMode) {
		this.darkMode = darkMode;
	}

	public boolean isNotifications() {
		return notifications;
	}

	public void setNotifications(boolean notifications) {
		this.notifications = notifications;
	}

	@Override
	public String toString() {
		return "Users [id=" + id + ", name=" + name + ", email=" + email + "]";
	}
}