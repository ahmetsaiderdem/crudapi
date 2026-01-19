package com.example.crudapi.domain;

import com.example.crudapi.api.DuplicateEmailException;
import com.example.crudapi.api.NotFoundException;
import com.example.crudapi.api.dto.UserDtos;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repo;


    public UserService(UserRepository repo){
        this.repo=repo;
    }


    public UserDtos.UserRespone create(UserDtos.UserCreateRequest req){

        try {
            long id= repo.insert(req.firstName(),req.lastName(),req.email(),req.phone());

            return new UserDtos.UserRespone(id, req.firstName(),req.lastName(),req.email(),req.phone(),null,null);

        }catch (DuplicateKeyException e){
            throw new RuntimeException("Email already exists");
        }

    }

    public List<UserDtos.UserRespone> list(){
        return repo.findall().stream()

                .map(u->new UserDtos.UserRespone(
                        u.id(),u.firstName(),u.lastName(),u.email(),u.phone(),u.createdAt(),u.updateAt()
                ))
                .toList();
    }

    public UserDtos.UserRespone get(long id){
        User u=repo.findById(id).orElseThrow(()-> new NotFoundException("User not found: "+id));

        return new UserDtos.UserRespone(
                u.id(),
                u.firstName(),
                u.lastName(),
                u.email(),
                u.phone(),
                u.createdAt(),
                u.updateAt()
        );
    }

    public UserDtos.UserRespone update(long id, UserDtos.UserCreateRequest req){
        repo.findById(id)
                .orElseThrow(()-> new NotFoundException("User not found: "+id));

        try {
            int affected=repo.update(id,req.firstName(),req.lastName(),req.email(),req.phone());
            if (affected==0)throw new NotFoundException("User not found: "+id);

            User updated= repo.findById(id).orElseThrow(()-> new NotFoundException("User not found after update (unexpected): "+id));

            return toResponse(updated);
        }catch (DuplicateKeyException e){
            throw new DuplicateKeyException("Email already exists");
        }
    }

    public void delete(long id){
        int affected=repo.delete(id);
        if (affected==0)throw new NotFoundException("User not found"+id);
    }

    public List<UserDtos.UserRespone> list(String q,int limit,int offset,String sort,String dir){

        return repo.findAllPaged(q,limit,offset,sort,dir)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public UserDtos.PagedUsersResponse listPaged(String q,int limit,int offset,String sort,String dir){
        var items= repo.findAllPaged(q,limit,offset,sort,dir)
                .stream()
                .map(this::toResponse)
                .toList();

        long total= repo.countAll(q);
        return new UserDtos.PagedUsersResponse(items,limit,offset,total);
    }

    public UserDtos.UserRespone patch(long id, UserDtos.UserPatchRequest req){

        repo.findById(id).orElseThrow(() -> new NotFoundException("User not found: " + id));

        boolean hasAny =
                req.firstName()!=null ||
                req.lastName()!=null ||
                req.email()!=null ||
                req.phone() != null;

        if (!hasAny){
            throw new IllegalArgumentException("No fields provided patch");
        }

        try {
            int affected=repo.patchUpdate(id, req.firstName(),req.lastName(), req.email(), req.phone());
            if (affected==0){
                throw new NotFoundException("User not found: " +id);
            }

            User updated=repo.findById(id)
                    .orElseThrow(() -> new NotFoundException("User not found after patch (unexpected): "+id) );

            return toResponse(updated);
        }catch (DuplicateKeyException e){
            throw new DuplicateEmailException("Email already exists");
        }
    }

    private UserDtos.UserRespone toResponse(User u){
        return new UserDtos.UserRespone(
                u.id(),
                u.firstName(),
                u.lastName(),
                u.email(),
                u.phone(),
                u.createdAt(),
                u.updateAt()
        );
    }


}
