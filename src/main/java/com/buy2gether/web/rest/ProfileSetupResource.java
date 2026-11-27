package com.buy2gether.web.rest;

import com.buy2gether.domain.Society;
import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.domain.User;
import com.buy2gether.domain.enumeration.AccountType;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.repository.SocietyRepository;
import com.buy2gether.repository.SupplierProfileLookupRepository;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@Transactional
public class ProfileSetupResource {

    private final UserRepository userRepository;
    private final UserProfileLookupRepository profileRepository;
    private final SupplierProfileLookupRepository supplierRepository;
    private final SocietyRepository societyRepository;

    public ProfileSetupResource(
        UserRepository userRepository,
        UserProfileLookupRepository profileRepository,
        SupplierProfileLookupRepository supplierRepository,
        SocietyRepository societyRepository
    ) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.supplierRepository = supplierRepository;
        this.societyRepository = societyRepository;
    }

    public record CompleteRequest(
        @Size(max = 50) String firstName,
        @Size(max = 50) String lastName,
        @Size(max = 15) String phone,
        @Size(max = 20) String flat,
        @Size(max = 5) String preferredLanguage,
        Long societyId,
        @Size(max = 100) String societyName,
        @Size(max = 100) String societyCity,
        @Size(max = 255) String societyAddress,
        @Size(max = 50) String deliverySlot,
        @Size(max = 100) String companyName,
        @Size(max = 15) String gstin,
        @Size(max = 10) String pan,
        @Size(max = 255) String address,
        @Size(max = 100) String city,
        @Size(max = 100) String state,
        @Size(max = 10) String pincode
    ) {}

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me() {
        User user = currentUser();
        if (user == null) {
            return msg(HttpStatus.UNAUTHORIZED, "Please log in.");
        }
        UserProfile p = profileRepository.findOneByUserId(user.getId()).orElse(null);
        if (p == null) {
            return msg(HttpStatus.NOT_FOUND, "No profile found for this account.");
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("email", user.getEmail());
        out.put("firstName", user.getFirstName());
        out.put("lastName", user.getLastName());
        out.put("accountType", p.getAccountType());
        out.put("phone", p.getPhone());
        out.put("flat", p.getFlat());
        out.put("societyId", p.getSociety() == null ? null : p.getSociety().getId());
        out.put("emailVerified", p.getEmailVerified());
        out.put("approved", p.getApproved());
        out.put("profileComplete", p.getProfileComplete());
        return ResponseEntity.ok(out);
    }
    @PostMapping("/complete")
    public ResponseEntity<Map<String, Object>> complete(@Valid @RequestBody CompleteRequest req) {
        User user = currentUser();
        if (user == null) {
            return msg(HttpStatus.UNAUTHORIZED, "Please log in.");
        }
        UserProfile p = profileRepository.findOneByUserId(user.getId()).orElse(null);
        if (p == null) {
            return msg(HttpStatus.NOT_FOUND, "No profile found for this account.");
        }
        if (!blank(req.firstName())) user.setFirstName(req.firstName());
        if (!blank(req.lastName())) user.setLastName(req.lastName());
        userRepository.save(user);
        if (!blank(req.phone())) p.setPhone(req.phone());
        if (!blank(req.preferredLanguage())) p.setPreferredLanguage(req.preferredLanguage());

        String type = p.getAccountType().name();
        if (type.equals("RESIDENT")) {
            if (blank(req.flat()) || req.societyId() == null) {
                return msg(HttpStatus.BAD_REQUEST, "Flat and society are required.");
            }
            Society s = societyRepository.findById(req.societyId()).orElse(null);
            if (s == null) {
                return msg(HttpStatus.BAD_REQUEST, "Society not found.");
            }
            p.setFlat(req.flat());
            boolean moved = p.getSociety() == null || !s.getId().equals(p.getSociety().getId());
            p.setSociety(s);
            if (moved) { p.setApproved(!profileRepository.existsBySocietyIdAndAccountType(s.getId(), AccountType.SOCIETY_ADMIN)); }
        } else if (type.equals("SOCIETY_ADMIN")) {
            if (blank(req.societyName()) || blank(req.societyCity()) || blank(req.societyAddress())) {
                return msg(HttpStatus.BAD_REQUEST, "Society name, city and address are required.");
            }
            Society s = p.getSociety() != null ? p.getSociety() : new Society();
            s.setName(req.societyName());
            s.setCity(req.societyCity());
            s.setAddress(req.societyAddress());
            s.setDeliverySlot(blank(req.deliverySlot()) ? "Morning" : req.deliverySlot());
            if (s.getVerified() == null) s.setVerified(false);
            p.setSociety(societyRepository.save(s));
            if (!blank(req.flat())) p.setFlat(req.flat());
        } else if (type.equals("SUPPLIER")) {
            if (blank(req.companyName()) || blank(req.address()) || blank(req.city()) || blank(req.state()) || blank(req.pincode())) {
                return msg(HttpStatus.BAD_REQUEST, "Company name, address, city, state and pincode are required.");
            }
            SupplierProfile sp = supplierRepository.findOneByUserId(user.getId()).orElseGet(SupplierProfile::new);
            sp.setCompanyName(req.companyName());
            sp.setGstin(blank(req.gstin()) ? null : req.gstin().trim().toUpperCase());
            sp.setPan(blank(req.pan()) ? null : req.pan().trim().toUpperCase());
            sp.setAddress(req.address());
            sp.setCity(req.city());
            sp.setState(req.state());
            sp.setPincode(req.pincode());
            sp.setGstRegistered(!blank(req.gstin()));
            if (sp.getInvoicePrefix() == null) sp.setInvoicePrefix("INV");
            if (sp.getNextInvoiceNo() == null) sp.setNextInvoiceNo(1L);
            sp.setUser(user);
            supplierRepository.save(sp);
        }
        p.setProfileComplete(true);
        profileRepository.save(p);
        return msg(HttpStatus.OK, "Profile saved.");
    }

    private User currentUser() {
        return SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).orElse(null);
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private ResponseEntity<Map<String, Object>> msg(HttpStatus status, String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("message", text);
        return ResponseEntity.status(status).body(m);
    }
}