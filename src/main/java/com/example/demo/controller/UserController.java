
package com.example.demo.controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import com.example.demo.helper.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dao.ContactRepository;
import com.example.demo.dao.UserRepository;
import com.example.demo.entities.Contact;
import com.example.demo.entities.User;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContactRepository contactRepository;
    // Add logged-in user details to model
    @ModelAttribute
    public void addCommonData(Model model, Principal principal) {
        String userName = principal.getName();
        System.out.println("USERNAME: " + userName);

        User user = userRepository.getUserByUserName(userName);
        System.out.println("User: " + user);

        model.addAttribute("user", user);
    }

    // dashboard home
    @RequestMapping("/index")
    public String dashboard(Model model) {
        model.addAttribute("title", "User Dashboard");
        return "normal/user_dashboard";
    }

    // open contact form handler
    @GetMapping("/add-contact")
    public String openFormAddContact(Model model) {
        model.addAttribute("title", "Add Contact");
        model.addAttribute("contact", new Contact());
        return "normal/add_contact_form";
    }

    // add contact form
    @PostMapping("/process-contact")
    public String processContact(
            @ModelAttribute Contact contact,
            @RequestParam("profileImage") MultipartFile file,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            String name = principal.getName();
            User user = userRepository.getUserByUserName(name);

            contact.setUser(user);

            if (file.isEmpty()) {
                System.out.println("File is Empty");
                contact.setImage("default.png"); // fallback image
            } else {
                contact.setImage(file.getOriginalFilename());

                File saveFile = new ClassPathResource("static/img").getFile();
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + file.getOriginalFilename());

                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("File Uploaded");
            }

            user.getContacts().add(contact);
            this.userRepository.save(user);

            System.out.println("Contact Data: " + contact);
            System.out.println("Data Added to DB");

            redirectAttributes.addFlashAttribute("message",
                    new Message("Your Contact has been added successfully!", "success"));

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();

            redirectAttributes.addFlashAttribute("message",
                    new Message("Something went wrong, please try again!", "danger"));
        }

        // Redirect so that flash attributes work (no form resubmission issue)
        return "redirect:/user/add-contact";
    }
    
//    show contact handler
    @GetMapping("/show-contacts/{page}")
    public String showContatcs(@PathVariable("page") Integer page, Model m, Principal principal) { 
    	
    	m.addAttribute("title", "View Contatcs");
    	
    	String userName=principal.getName();
    	User user= this.userRepository.getUserByUserName(userName);
    	
    	// current page
    	//contact per page
    	 Pageable pageable= PageRequest.of(page, 5);
    Page<Contact> contacts	=this.contactRepository.findContactByUser(user.getId(),pageable);
    
    m.addAttribute("contacts",contacts);
    m.addAttribute("currentPage",page);
    m.addAttribute("totalPages",contacts.getTotalPages());
    	return "normal/show_Contacts";
    }
}



//package com.example.demo.controller;
//
//import java.io.File;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.nio.file.StandardCopyOption;
//import java.security.Principal;
//import com.example.demo.helper.Message;
//
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.ModelAttribute;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.multipart.MultipartFile;
//
//import com.example.demo.dao.UserRepository;
//import com.example.demo.entities.Contact;
//import com.example.demo.entities.User;
//
//import jakarta.servlet.http.HttpSession;
//
//
//@Controller
//@RequestMapping("/user")
//public class UserController {
//
//	@Autowired
//	private UserRepository userRepository;
//	
//	@ModelAttribute
//	public void addCommonData(Model model , Principal principal) {
//		
//		String userName=principal.getName();
//		System.out.println("USERNAME"+ userName);
//		
//		//get user using username
//		
//	User user =	userRepository.getUserByUserName(userName);
//	System.out.println("User "+ user);
//	
//	 model.addAttribute("user",user);
//	}
//	
//	
//	// dashboard home
//	@RequestMapping("/index")
//	public String dashboard(Model model, Principal principal) {
//		
//		model.addAttribute("title", "User Dashboard");
//		return "normal/user_dashboard";
//	}
//	
//	
//	//open contact form handler
//	@GetMapping("/add-contact")
//	public  String openFormAddContact(Model model) {
//		model.addAttribute("title", "Add Contact");
//		model.addAttribute("contact", new Contact());
//		
//		return "normal/add_contact_form";
//	}
//	
//	//add contact form
//	@PostMapping("/process-contact")
//	public String processContact(@ModelAttribute Contact contact,@RequestParam("profileImage") MultipartFile file, 
//			Principal principal, HttpSession session) {
//		
//		try {
//		String name=principal.getName();
//		User user =	userRepository.getUserByUserName(name);
//		
//		contact.setUser(user);
//		
//		if (file.isEmpty()) {
//			
//			System.out.println("File is Empty ");
//			
//		} else {
//
//			contact.setImage(file.getOriginalFilename());
//			
//			File saveFile= new ClassPathResource("static/img").getFile();
//		Path path =	Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
//			
//		Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
//		System.out.println("File is Uploaded ");
//		}
//		
//		
//		user.getContacts().add(contact);
//		this.userRepository.save(user);
//		
//		System.out.println("Data "+ contact);
//		
//		System.out.println("Data Added to DB ");
//		
//		session.setAttribute("message", new Message("Your Contact is Added & Add More!!","success" ));
//		
//		}catch (Exception e) {
//			// TODO: handle exception
//			System.out.println("ERROR "+ e.getMessage());
//			e.printStackTrace();
//			
//			session.setAttribute("message", new Message("Something Went Wrong try again !!","danger" ));
//			
//		}
//		
//		return "normal/add_contact_form";
//	}
//}
