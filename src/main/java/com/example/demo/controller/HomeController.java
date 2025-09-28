package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.SmartContactManagerApplication;
import com.example.demo.dao.UserRepository;
import com.example.demo.entities.User;
import com.example.demo.helper.Message;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;


@Controller
public class HomeController {

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	
	@Autowired
	private UserRepository userRepository;
	
   
	@RequestMapping("/")
	public String home(Model model) {
		
		model.addAttribute("title", "Home - Smart Contact Manager");
		
		return "home";
	}
	
	
	@RequestMapping("/about")
	public String about(Model model) {
		
		model.addAttribute("title", "About - Smart Contact Manager");
		
		return "about";
	}
	
	@RequestMapping("/signup")
	public String signup(Model model) {
		
		model.addAttribute("title", "Register - Smart Contact Manager");
		model.addAttribute("user", new User());
		
		return "signup";
	}
	
//	handler for registering user
	/*
	 * @RequestMapping(value = "do_register", method= RequestMethod.POST) public
	 * String registerUser(@ModelAttribute("user") User user, @RequestParam(value =
	 * "agreement", defaultValue = "false") boolean agreement, Model model,
	 * HttpSession session ) {
	 * 
	 * try {
	 * 
	 * 
	 * if(!agreement) {
	 * System.out.println(" You have not Agree terms and Conditions "); throw new
	 * Exception("You have not Agree terms and Conditions"); }
	 * user.setRole("ROLE_USER"); user.setEnabled(true);
	 * user.setImageUrl("default.png");
	 * 
	 * System.out.println("Agreement "+agreement); System.out.println("USER "+user);
	 * 
	 * User result = this.userRepository.save(user);
	 * 
	 * model.addAttribute("user", new User());
	 * 
	 * session.setAttribute("message", new Message("Successfully Register !!"
	 * ,"alert-success"));
	 * 
	 * return "signup";
	 * 
	 * 
	 * } catch (Exception e) { e.printStackTrace();
	 * 
	 * model.addAttribute("user",user);
	 * 
	 * session.setAttribute("message", new
	 * Message("Something Went Wrong !!"+e.getMessage() ,"alert-danger"));
	 * 
	 * return "signup"; }
	 * 
	 * 
	 * }
	 */
	
	
	@RequestMapping(value = "do_register", method= RequestMethod.POST)
	public String registerUser(@Valid
	        @ModelAttribute("user") User user,BindingResult result1,
	        @RequestParam(value = "agreement", defaultValue = "false") boolean agreement,
	        Model model, 
	        RedirectAttributes redirectAttributes) {

	    try {
	        if (!agreement) {
	            throw new Exception("You have not agreed to terms and conditions");
	        }

	        if(result1.hasErrors()) {
	        	System.out.println("ERROR"+result1.toString());
	        	model.addAttribute("user",user);
	        	return "signup";
	        }
	        
	        user.setRole("ROLE_USER");
	        user.setEnabled(true);
	        user.setImageUrl("default.png");

	        user.setPassword(passwordEncoder.encode(user.getPassword()));
	        
	    	System.out.println("Agreement"+agreement);
	        
	        User result = this.userRepository.save(user);

	        model.addAttribute("user", new User());

	        // ✅ success message
	        redirectAttributes.addFlashAttribute("message",
	                new Message("Successfully Registered !!", "alert-success"));

	        return "redirect:/signup"; // ✅ redirect after POST

	    } catch (Exception e) {
	        e.printStackTrace();
	        model.addAttribute("user", user);

	        // ✅ error message
	        redirectAttributes.addFlashAttribute("message",
	                new Message("Something Went Wrong !! " + e.getMessage(), "alert-danger"));

	        return "redirect:/signup";
	    }
	}

	@GetMapping("/signin")
	public String customLogin(Model model) {
		
	model.addAttribute("title","Login page");	
		return "login";
	}
	
	
}
