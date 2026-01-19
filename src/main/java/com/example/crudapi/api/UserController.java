package com.example.crudapi.api;

import com.example.crudapi.api.dto.UserDtos;
import com.example.crudapi.domain.User;
import com.example.crudapi.domain.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service){
        this.service=service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDtos.UserRespone create(@Valid @RequestBody UserDtos.UserCreateRequest req){
        return service.create(req);
    }

    @GetMapping
    public UserDtos.PagedUsersResponse list(

            @RequestParam(required = false)String q,
            @RequestParam(defaultValue = "20")int limit,
            @RequestParam(defaultValue = "0" )int offset,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc")String dir
    ){
        if (limit <1)limit=1;
        if (limit>100)limit=100;
        if (offset<0) offset=0;
        return service.listPaged(q,limit,offset,sort,dir);
    }


    @GetMapping("/{id}")
    public UserDtos.UserRespone get(@PathVariable long id){
        return service.get(id);
    }

    @PutMapping("/{id}")
    public UserDtos.UserRespone update(@PathVariable long id, @Valid @RequestBody UserDtos.UserCreateRequest req){
        return service.update(id,req);

    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id){
        service.delete(id);
    }

    @PatchMapping("/{id}")
    public UserDtos.UserRespone patch(
            @PathVariable long id,
            @RequestBody UserDtos.UserPatchRequest req
            ){
        return service.patch(id,req);
    }


}
