package com.smartcontectmanager.config;




import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.smartcontectmanager.dao.UserRepository;
import com.smartcontectmanager.entities.Users;
// ✅ IMPORT SAHI HAI?

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;  // ✅ YEH SAHI HAI

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

		// Users user = userRepository.findByEmail(username);  // ✅ METHOD 1
		Users user = userRepository.getUserByUserName(username);  // ✅ METHOD 2

		if(user == null) {
			throw new UsernameNotFoundException("Could not found user !! Username: " + username);
		}

		CustomUserDetails customUserDetails = new CustomUserDetails(user);
		return customUserDetails;
	}
}