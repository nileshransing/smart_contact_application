
package com.example.demo.controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;

import java.util.Optional;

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
import org.springframework.web.bind.annotation.RequestMethod;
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

                contact.setImage("contact.png"); // fallback image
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

    // show contact handler
    @GetMapping("/show-contacts/{page}")
    public String showContatcs(@PathVariable("page") Integer page, Model m, Principal principal) {

        m.addAttribute("title", "View Contatcs");

        String userName = principal.getName();
        User user = this.userRepository.getUserByUserName(userName);

        // current page
        // contact per page
        Pageable pageable = PageRequest.of(page, 5);
        Page<Contact> contacts = this.contactRepository.findContactByUser(user.getId(), pageable);

        m.addAttribute("contacts", contacts);
        m.addAttribute("currentPage", page);
        m.addAttribute("totalPages", contacts.getTotalPages());
        return "normal/show_contacts";
    }

    // showing particular contact details
    @RequestMapping("/{cId}/contact")
    public String showContactDetails(@PathVariable("cId") Integer cId, Model model, Principal principal) {

        System.out.println("CID " + cId);

        Optional<Contact> contactOptional = this.contactRepository.findById(cId);
        Contact contact = contactOptional.get();

        String userName = principal.getName();
        User user = this.userRepository.getUserByUserName(userName);

        if (user.getId() == contact.getUser().getId()) {
            model.addAttribute("contact", contact);
            model.addAttribute("title", contact.getName());
        }

        return "normal/contact_details";
    }

    // delete contact handler

    @GetMapping("/delete/{cid}")
    public String deleteContact(@PathVariable("cid") Integer cId, Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            Contact contact = contactRepository.findById(cId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid contact ID: " + cId));

            User user = userRepository.getUserByUserName(principal.getName());

            if (contact.getUser().getId() == (user.getId())) {

                user.getContacts().remove(contact);
                this.userRepository.save(user);

                redirectAttributes.addFlashAttribute("message",
                        new Message("Contact deleted successfully!", "success"));
            } else {
                redirectAttributes.addFlashAttribute("message",
                        new Message("You are not authorized to delete this contact!", "danger"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("message",
                    new Message("Something went wrong while deleting!", "danger"));
        }

        return "redirect:/user/show-contacts/0";
    }

    // update contact handler
    @PostMapping("/update-contact/{cid}")
    public String updateForm(@PathVariable("cid") Integer cid, Model m) {

        m.addAttribute("title", "Update Contact");

        Contact contact = this.contactRepository.findById(cid).get();
        m.addAttribute("contact", contact);

        return "normal/update_form";
    }

    // update contact handler
    @RequestMapping(value = "/process-update", method = RequestMethod.POST)
    public String updateHandler(@ModelAttribute Contact contact, @RequestParam("profileImage") MultipartFile file,
            Model m, RedirectAttributes redirectAttributes, Principal principal) {

        try {

            // old contact details
            Contact oldContactDetails = this.contactRepository.findById(contact.getcId()).get();

            // image

            if (!file.isEmpty()) {

                // file work
                // rewrite

                // delete old photo
                File deleteFile = new ClassPathResource("static/img").getFile();
                File file1 = new File(deleteFile, oldContactDetails.getImage());
                file1.delete();

                // update new photo
                File saveFile = new ClassPathResource("static/img").getFile();
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + file.getOriginalFilename());

                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

                contact.setImage(file.getOriginalFilename());
            } else {
                contact.setImage(oldContactDetails.getImage());
            }
            User user = this.userRepository.getUserByUserName(principal.getName());

            contact.setUser(user);
            this.contactRepository.save(contact);

            // Flash success message
            redirectAttributes.addFlashAttribute("message", new Message("Contact updated successfully!", "success"));
            // session.setAttribute("message", new Message("Your contact is Updated..",
            // "success"));

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("message",
                    new Message("Something went wrong while updating!", "danger"));
        }

        System.out.println("Contact Name " + contact.getName());
        System.out.println("Contact ID " + contact.getcId());

        return "redirect:/user/" + contact.getcId() + "/contact";
    }

    // your profile handler

    @GetMapping("/profile")
    public String yourProfile(Model model) {
        model.addAttribute("title", "Profile Page");

        return "normal/profile";
    }

}
