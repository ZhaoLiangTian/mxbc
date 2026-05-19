package com.mixue.pos.controller;

import com.mixue.pos.dto.Result;
import com.mixue.pos.entity.Admin;
import com.mixue.pos.mapper.AdminMapper;
import com.mixue.pos.util.JwtUtil;
import com.mixue.pos.util.PasswordUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/admin")
public class AdminPageController {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping({"", "/"})
    public String index() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    @ResponseBody
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params,
                                              HttpServletRequest request) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || password == null) {
            return Result.error("用户名或密码不能为空");
        }

        Admin admin = adminMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, username)
        );

        if (admin == null) {
            return Result.error("用户名或密码错误");
        }

        if (!PasswordUtils.matches(password, admin.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        if (admin.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }

        String token = jwtUtil.generateToken(admin.getId(), "admin", admin.getRoleId());

        HttpSession session = request.getSession();
        session.setAttribute("adminToken", token);
        session.setAttribute("adminId", admin.getId());
        session.setAttribute("adminUsername", admin.getUsername());
        session.setAttribute("adminRoleId", admin.getRoleId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("roleId", admin.getRoleId());

        log.info("管理员登录成功: {}, roleId={}", admin.getUsername(), admin.getRoleId());
        return Result.success(result);
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminToken") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("username", session.getAttribute("adminUsername"));
        model.addAttribute("roleId", session.getAttribute("adminRoleId"));
        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String products(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminToken") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("username", session.getAttribute("adminUsername"));
        model.addAttribute("roleId", session.getAttribute("adminRoleId"));
        return "admin/products";
    }

    @GetMapping("/pickup-orders")
    public String pickupOrders(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminToken") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("username", session.getAttribute("adminUsername"));
        model.addAttribute("roleId", session.getAttribute("adminRoleId"));
        return "admin/pickup-orders";
    }

    @GetMapping("/delivery-orders")
    public String deliveryOrders(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminToken") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("username", session.getAttribute("adminUsername"));
        model.addAttribute("roleId", session.getAttribute("adminRoleId"));
        return "admin/delivery-orders";
    }

    @GetMapping("/users")
    public String users(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminToken") == null) {
            return "redirect:/admin/login";
        }
        Integer roleId = (Integer) session.getAttribute("adminRoleId");
        if (roleId == null || roleId != 1) {
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("username", session.getAttribute("adminUsername"));
        model.addAttribute("roleId", roleId);
        return "admin/users";
    }

    @GetMapping("/specifications")
    public String specifications(@RequestParam(required = false) Long productId, Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminToken") == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("username", session.getAttribute("adminUsername"));
        model.addAttribute("roleId", session.getAttribute("adminRoleId"));
        model.addAttribute("productId", productId);
        return "admin/specifications";
    }
}