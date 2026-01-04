//spring333
package com.vbs.demo.controller;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController //ye anotation data ko json me convert karta hai
@CrossOrigin(origins = "*")

public class UserController {
    @Autowired //interface ka object nahi ban sakta toh @Autowired usko object banane ka kam karta hai
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        History h1 = new History();
        h1.setDescription("User Self Created :"+user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user); //ye function batata hai ki hai data ko save kar or usko user(object) pass kiya hai
        return"Successfully Registered";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u){

        User user = userRepo.findByUsername(u.getUsername());
        if(user==null)
        {
            return "user not found";
        }
        if(!user.getPassword().equals(u.getPassword()))
        {
            return"password doesn't match";
        }
        if(!user.getRole().equals(u.getRole()))
        {
            return"role doesn't match";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user=userRepo.findById(id).orElseThrow(()->new RuntimeException(("User not found")));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj){
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("NOT FOUND"));
        History h1 = new History();
        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(obj.getValue().equals(user.getName()))  return "Cannot be Same";
            h1.setDescription("User changed name from "+user.getName()+" to "+obj.getValue());
            user.setName(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("password"))
        {
            if (obj.getValue().equals(user.getPassword()))  return "Cannot be Same";
            h1.setDescription("User changed password "+user.getUsername());
            user.setPassword(obj.getValue());

        }
        else if (obj.getKey().equalsIgnoreCase("email"))
        {
            User user2=userRepo.findByEmail(obj.getValue());
            if (obj.getValue().equals(user.getEmail()))  return "Cannot be Same";
            if (user2 != null) return "Email Exist";
            h1.setDescription("User changed email from "+user.getEmail()+" to "+obj.getValue());
            user.setEmail(obj.getValue());
        }
        else
        {
            return "invalid key";
        }
        historyRepo.save(h1);
        userRepo.save(user);
        return "Updated Successfully";

    }

    @PostMapping("/add/{adminId}")
    public String add(@RequestBody User user,@PathVariable int adminId)
    {
        History h1= new History();
        h1.setDescription("User "+user.getUsername()+"Created by Admin : "+adminId);
        historyRepo.save(h1);
        userRepo.save(user);
        return "Updated Successfully";
    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order )
    {
        Sort sort ;
        if(order.equalsIgnoreCase("desc"))
        {
            sort =Sort.by(sortBy).descending();
        }
        else
        {
            sort=Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> getUsers(@PathVariable String keyword)
    {
        return userRepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId,@PathVariable int adminId)
    {
        User user=userRepo.findById(userId).orElseThrow(()->new RuntimeException("NOT FOUND"));
        if(user.getBalance()>0)
        {
            return  "Balance Should be Zero";
        }
        History h1=new History();
        h1.setDescription("User "+user.getUsername()+" Deleted by admin "+adminId);
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User Deleted Successfully";
    }
}