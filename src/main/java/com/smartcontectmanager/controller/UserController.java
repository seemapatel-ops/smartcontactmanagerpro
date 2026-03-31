package com.smartcontectmanager.controller;

import com.smartcontectmanager.dao.ContactRepository;
import com.smartcontectmanager.dao.UserRepository;
import com.smartcontectmanager.entities.Contact;
import com.smartcontectmanager.entities.Users;
import com.smartcontectmanager.helper.Message;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.Optional;

@Controller
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ContactRepository contactRepository;

	// ------------------ COMMON DATA FOR ALL PAGES ------------------

	@GetMapping({"/index", "/dashboard"})
	public String dashboard(Model model, Principal principal) {
		model.addAttribute("title", "User Dashboard");

		if (principal != null) {
			Users user = userRepository.getUserByUserName(principal.getName());
			model.addAttribute("user", user);

			try {
				long totalContacts = contactRepository.countContactsByUser(user.getId());
				long newContacts = 0; // optional
				long activeContacts = contactRepository.countContactsByUser(user.getId());

				model.addAttribute("totalContacts", totalContacts);
				model.addAttribute("newContacts", newContacts);
				model.addAttribute("activeContacts", activeContacts);
			} catch (Exception e) {
				model.addAttribute("totalContacts", 0);
				model.addAttribute("newContacts", 0);
				model.addAttribute("activeContacts", 0);
			}
		}

		return "normal/user_dashboard";
	}
	// ------------------ ADD CONTACT ------------------
	@GetMapping("/add-contact")
	public String openAddContactForm(Model model) {
		model.addAttribute("title", "Add Contact");
		model.addAttribute("contact", new Contact());
		return "normal/add_contact"; // normal folder
	}
	@PostMapping("/process-contact")
	public String processContact(@Valid @ModelAttribute("contact") Contact contact,
			BindingResult result,
			@RequestParam("profileImage") MultipartFile file,
			Principal principal,
			HttpSession session) {

		if (result.hasErrors()) {
			return "normal/add_contact";
		}

		try {
			Users user = userRepository.getUserByUserName(principal.getName());

			if (file.isEmpty() || file.getOriginalFilename().isEmpty()) {
				contact.setImage("phone.png");
			} else {
				// Create upload directory in project root or absolute path
				String uploadDir = System.getProperty("user.dir") + "/uploads/";
				File directory = new File(uploadDir);
				if (!directory.exists()) {
					directory.mkdirs();
				}

				String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
				Path path = Paths.get(uploadDir, fileName);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				contact.setImage(fileName);
			}

			contact.setUser(user);
			user.getContacts().add(contact);
			userRepository.save(user);

			session.setAttribute("message", new Message("Contact added successfully!", "success"));
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("message", new Message("Something went wrong! " + e.getMessage(), "danger"));
			return "normal/add_contact";
		}

		return "redirect:/user/add-contact";
	}
	// ------------------ SHOW CONTACTS ------------------
	@GetMapping("/show-contacts")
	public String showContacts(@RequestParam(value = "page", defaultValue = "0") Integer page,
			Model model, Principal principal) {

		Users user = userRepository.getUserByUserName(principal.getName());

		Page<Contact> contacts =
				contactRepository.findContactsByUser(user.getId(), PageRequest.of(page, 5));

		model.addAttribute("contacts", contacts);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", contacts.getTotalPages());
		model.addAttribute("title", "View Contact");

		return "normal/view_contact";
	}


	// ------------------ CONTACT DETAIL ------------------
	@GetMapping("/contact/{cId}")
	public String showContactDetail(@PathVariable("cId") Integer cId,
			Model model, Principal principal) {

		Optional<Contact> optionalContact = contactRepository.findById(cId);

		if (optionalContact.isEmpty()) {
			return "redirect:/user/show-contacts?page=0";
		}

		Contact contact = optionalContact.get();
		Users user = userRepository.getUserByUserName(principal.getName());

		if (user.getId() != contact.getUser().getId()) {
			return "redirect:/user/show-contacts?page=0";
		}

		model.addAttribute("contact", contact);
		model.addAttribute("title", contact.getName());

		return "normal/contact_detail";
	}


	// ------------------ DELETE CONTACT ------------------
	@GetMapping("/delete/{cId}")
	public String deleteContact(@PathVariable("cId") Integer cId,
			Principal principal,
			HttpSession session) {

		Optional<Contact> contactOptional = contactRepository.findById(cId);

		if (contactOptional.isEmpty()) {
			session.setAttribute("message", new Message("Contact not found!", "danger"));
			return "redirect:/user/show-contacts?page=0";
		}

		Contact contact = contactOptional.get();
		Users user = userRepository.getUserByUserName(principal.getName());

		if (user.getId() == contact.getUser().getId()) {

			user.getContacts().remove(contact);
			contact.setUser(null);

			userRepository.save(user);
			contactRepository.delete(contact);

			session.setAttribute("message", new Message("Contact deleted successfully!", "success"));

		} else {

			session.setAttribute("message", new Message("Unauthorized action!", "danger"));

		}

		return "redirect:/user/show-contacts?page=0";
	}


	// ------------------ UPDATE CONTACT ------------------
	@GetMapping("/update-contact/{cId}")
	public String showUpdateForm(@PathVariable("cId") Integer cId,
			Model model,
			Principal principal,
			HttpSession session) {

		Optional<Contact> contactOpt = contactRepository.findById(cId);

		if (contactOpt.isEmpty())
			return "redirect:/user/show-contacts?page=0";

		Contact contact = contactOpt.get();
		Users user = userRepository.getUserByUserName(principal.getName());

		if (user.getId() != contact.getUser().getId()) {

			session.setAttribute("message", new Message("Unauthorized access!", "danger"));

			return "redirect:/user/show-contacts?page=0";
		}

		model.addAttribute("contact", contact);

		return "normal/update_contact";
	}



	@PostMapping("/update-contact/{cId}")
	public String updateContact(@PathVariable("cId") Integer cId,
			@Valid @ModelAttribute("contact") Contact contact,
			BindingResult result,
			@RequestParam("profileImage") MultipartFile file,
			Principal principal,
			HttpSession session) {

		if (result.hasErrors()) {

			return "normal/update_contact";

		}

		try {

			Optional<Contact> contactOpt = contactRepository.findById(cId);

			if (contactOpt.isEmpty()) {

				session.setAttribute("message", new Message("Contact not found!", "danger"));

				return "redirect:/user/show-contacts?page=0";

			}

			Contact existingContact = contactOpt.get();
			Users user = userRepository.getUserByUserName(principal.getName());

			if (user.getId() != existingContact.getUser().getId()) {

				session.setAttribute("message", new Message("Unauthorized action!", "danger"));

				return "redirect:/user/show-contacts?page=0";

			}

			existingContact.setName(contact.getName());
			existingContact.setEmail(contact.getEmail());
			existingContact.setPhone(contact.getPhone());
			existingContact.setDescription(contact.getDescription());


			if (!file.isEmpty()) {

				File saveFile = new ClassPathResource("static/img").getFile();

				Path path = Paths.get(saveFile.getAbsolutePath(), file.getOriginalFilename());

				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				existingContact.setImage(file.getOriginalFilename());

			}

			contactRepository.save(existingContact);

			session.setAttribute("message", new Message("Contact updated successfully!", "success"));

		}

		catch (Exception e) {

			e.printStackTrace();

			session.setAttribute("message", new Message("Something went wrong!", "danger"));

		}

		return "redirect:/user/show-contacts?page=0";

	}
	// ------------------ PROFILE ------------------
	@GetMapping("/profile")
	public String yourProfile(Model model, Principal principal) {
		Users user = userRepository.getUserByUserName(principal.getName());
		model.addAttribute("user", user);
		model.addAttribute("title", "My Profile");
		return "normal/profile"; // normal folder
	}

	@GetMapping("/edit-profile")
	public String openEditProfile(Model model, Principal principal) {
		Users user = userRepository.getUserByUserName(principal.getName());
		model.addAttribute("user", user);
		model.addAttribute("title", "Edit Profile");
		return "normal/edit_profile"; // normal folder
	}

	@PostMapping("/update-profile")
	public String updateProfile(@ModelAttribute("user") Users user,
			Principal principal,
			HttpSession session) {

		Users oldUser = userRepository.getUserByUserName(principal.getName());
		oldUser.setName(user.getName());
		oldUser.setEmail(user.getEmail());
		oldUser.setAbout(user.getAbout());
		userRepository.save(oldUser);

		session.setAttribute("message", new Message("Profile updated successfully!", "success"));
		return "redirect:/user/profile";
	}

	// ------------------ SETTINGS ------------------
	@GetMapping("/settings")
	public String openSettings(Model model, Principal principal) {
		Users user = userRepository.getUserByUserName(principal.getName());
		model.addAttribute("user", user);
		model.addAttribute("title", "Settings");
		return "normal/setting"; // normal folder
	}

	@PostMapping("/update-setting")
	public String updateSettings(@ModelAttribute("user") Users user,
			@RequestParam(value = "password", required = false) String password,
			@RequestParam(value = "confirmPassword", required = false) String confirmPassword,
			Principal principal,
			HttpSession session) {

		Users oldUser = userRepository.getUserByUserName(principal.getName());

		oldUser.setName(user.getName());
		oldUser.setEmail(user.getEmail());

		if (password != null && !password.isEmpty()) {
			if (password.equals(confirmPassword)) {
				oldUser.setPassword(password); // ⚠️ Use BCryptPasswordEncoder in production
				session.setAttribute("message", new Message("Password changed successfully!", "success"));
			} else {
				session.setAttribute("message", new Message("Passwords do not match!", "danger"));
				return "redirect:/user/setting";
			}
		}

		oldUser.setNotifications(user.isNotifications());
		oldUser.setDarkMode(user.isDarkMode());

		userRepository.save(oldUser);
		session.setAttribute("message", new Message("Settings updated successfully!", "success"));

		return "redirect:/user/setting";
	}
	// ========== FAVORITE CONTACTS ==========

	// Show favorite contacts page
	@GetMapping("/favorite-contacts")
	public String showFavorites(@RequestParam(defaultValue = "0") int page, Model m, Principal p) {
		Users user = userRepository.getUserByUserName(p.getName());
		Pageable pageable = PageRequest.of(page, 6);

		m.addAttribute("contacts", contactRepository.findFavoriteContactsByUser(user.getId(), pageable));
		m.addAttribute("currentPage", page);
		m.addAttribute("totalFavorites", contactRepository.countFavoriteContactsByUser(user.getId()));
		return "normal/favorite_contacts";
	}

	// Add to favorite
	@GetMapping("/add-favorite/{id}")
	public String addFavorite(@PathVariable int id, Principal p, HttpSession session) {
		Contact c = contactRepository.findById(id).get();
		if (c.getUser().getId() == userRepository.getUserByUserName(p.getName()).getId()) {
			c.setFavorite(true);
			contactRepository.save(c);
			session.setAttribute("message", new Message("Added to favorites!", "success"));
		}
		return "redirect:/user/show-contacts";
	}

	// Remove from favorite
	@GetMapping("/remove-favorite/{id}")
	public String removeFavorite(@PathVariable int id, Principal p, HttpSession session) {
		Contact c = contactRepository.findById(id).get();
		if (c.getUser().getId() == userRepository.getUserByUserName(p.getName()).getId()) {
			c.setFavorite(false);
			contactRepository.save(c);
			session.setAttribute("message", new Message("Removed from favorites!", "success"));
		}
		return "redirect:/user/favorite-contacts";
	}
	//Help support page open
	@GetMapping("/help")
	public String helpSupportPage(Model model, Principal principal) {

		Users user = userRepository.getUserByUserName(principal.getName());
		model.addAttribute("user", user);
		model.addAttribute("title", "Help & Support");

		return "normal/help_support";
	}


	//Send support form
	@PostMapping("/send-support")
	public String sendSupport(@RequestParam("name") String name,
			@RequestParam("email") String email,
			@RequestParam("subject") String subject,
			@RequestParam("message") String message,
			HttpSession session) {

		System.out.println("Support Request");
		System.out.println(name);
		System.out.println(email);
		System.out.println(subject);
		System.out.println(message);

		session.setAttribute("message",
				new Message("Support request sent successfully!", "success"));

		return "redirect:/user/help";
	}
}
