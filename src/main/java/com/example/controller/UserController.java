package com.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.common.Result;
import com.example.entity.ConsumeRecord;
import com.example.entity.MemberInfo;
import com.example.entity.RechargeRecord;
import com.example.entity.SysUser;
import com.example.service.*;
import com.example.mapper.SysUserMapper;
import com.example.constant.MemberLevelConstant;
import com.example.utils.PasswordUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true")
public class UserController {

    private final SysUserService sysUserService;
    private final MemberInfoService memberInfoService;
    private final RechargeRecordService rechargeRecordService;
    private final MemberLevelService memberLevelService;
    private final ConsumeRecordService consumeRecordService;
    private final SysUserMapper sysUserMapper;


    public UserController(SysUserService sysUserService,
                          MemberInfoService memberInfoService,
                          RechargeRecordService rechargeRecordService,
                          MemberLevelService memberLevelService,
                          ConsumeRecordService consumeRecordService,
                          SysUserMapper sysUserMapper) {
        this.sysUserService = sysUserService;
        this.memberInfoService = memberInfoService;
        this.rechargeRecordService = rechargeRecordService;
        this.memberLevelService = memberLevelService;
        this.consumeRecordService = consumeRecordService;
        this.sysUserMapper = sysUserMapper;

    }
    //用户注册接口
    @PostMapping("/register")
    public Result<String> register(
            @RequestParam String username,
            @RequestParam String phone,
            @RequestParam String password,
            @RequestParam String confirmPassword) {

        // 1. 基础非空校验
        if (username.trim().isEmpty() || phone.trim().isEmpty() || password.trim().isEmpty() || confirmPassword.trim().isEmpty()) {
            return Result.badRequest("所有字段不能为空");
        }

        // 2. 手机号格式校验（11位）
        if (!Pattern.matches("^1[3-9]\\d{9}$", phone)) {
            return Result.badRequest("手机号格式不正确");
        }

        // 3. 密码长度校验（6-20位）
        if (password.length() < 6 || password.length() > 20) {
            return Result.badRequest("密码长度必须为6-20位");
        }

        // 4. 两次密码一致性校验
        if (!password.equals(confirmPassword)) {
            return Result.badRequest("两次输入的密码不一致");
        }

        // 5. 校验手机号是否已注册（复用现有Mapper方法）
        SysUser existUser = sysUserMapper.selectByPhone(phone);
        if (existUser != null) {
            return Result.badRequest("该手机号已注册，请直接登录");
        }

        // 6. 密码加密（复用现有工具类）
        String encryptPwd = PasswordUtils.encrypt(password);

        // 7. 构建用户对象（复用现有实体类）
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPhone(phone);
        user.setPassword(encryptPwd);
        user.setRole(2);       // 固定：普通用户
        user.setStatus(1);     // 固定：启用状态
        user.setCreateTime(new Date());

        // 8. 保存用户（复用MyBatis-Plus自带方法）
        boolean saveSuccess = sysUserService.save(user);
        if (saveSuccess) {
            return Result.success("注册成功，请登录");
        } else {
            return Result.error("注册失败，请稍后重试");
        }
    }


    // 获取当前登录用户
    @GetMapping("/currentUser")
    public Result<SysUser> currentUser(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Result.unauthorized("未登录");
        }

        Optional<Cookie> tokenCookie = Arrays.stream(cookies)
                .filter(c -> "userToken".equals(c.getName()))
                .findFirst();

        if (!tokenCookie.isPresent()) {
            return Result.unauthorized("登录态失效");
        }

        String token = tokenCookie.get().getValue();
        String phone = token.split("_")[0];

        // 查询当前用户完整信息
        SysUser user = sysUserService.getOne(new QueryWrapper<SysUser>()
                .eq("phone", phone)
                .eq("role", 2));

        if (user == null) {
            return Result.error("用户不存在");
        }

        return Result.success("获取用户信息成功", user);
    }

    // 1. 修改个人信息
    @PostMapping("/updateInfo")
    public Result<String> updateInfo(HttpServletRequest request,
                                     @RequestParam(required = false) String username) {
        SysUser currentUser = getCurrentUserByCookie(request);
        if (currentUser == null) {
            return Result.unauthorized("登录态失效");
        }

        if (username != null && !username.isEmpty()) {
            currentUser.setUsername(username);
        }

        sysUserService.updateById(currentUser);
        return Result.success("个人信息修改成功");
    }

    // 2. 查询会员卡信息
    @GetMapping("/cardInfo")
    public Result<MemberInfo> getCardInfo(HttpServletRequest request,
                                          @RequestParam(required = false) String phone) {
        SysUser currentUser = getCurrentUserByCookie(request);
        // 兜底：Cookie 失效时用手机号查普通用户（role=2）
        if (currentUser == null && phone != null && !phone.isEmpty()) {
            currentUser = sysUserService.getOne(new QueryWrapper<SysUser>()
                    .eq("phone", phone)
                    .eq("role", 2));
        }
        if (currentUser == null) {
            return Result.unauthorized("登录态失效");
        }

        QueryWrapper<MemberInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", currentUser.getId());
        MemberInfo memberInfo = memberInfoService.getOne(wrapper);

        if (memberInfo != null) {
            // 数据库字段 → 前端显示值
            switch (memberInfo.getMemberLevel()) {
                case "普通":
                    memberInfo.setMemberLevel(MemberLevelConstant.LEVEL_NORMAL);
                    break;
                case "银卡会员":
                    memberInfo.setMemberLevel(MemberLevelConstant.LEVEL_SILVER);
                    break;
                case "金卡会员":
                    memberInfo.setMemberLevel(MemberLevelConstant.LEVEL_GOLD);
                    break;
            }
            switch (memberInfo.getCurrentLevel()) {
                case "普通":
                    memberInfo.setCurrentLevel(MemberLevelConstant.LEVEL_NORMAL);
                    break;
                case "银卡会员":
                    memberInfo.setCurrentLevel(MemberLevelConstant.LEVEL_SILVER);
                    break;
                case "金卡会员":
                    memberInfo.setCurrentLevel(MemberLevelConstant.LEVEL_GOLD);
                    break;
            }
        }

        return Result.success("查询会员卡成功", memberInfo);
    }

    // 补充：获取手机号接口
    @GetMapping("/getUserPhone")
    public Result<String> getUserPhone(HttpServletRequest request,
                                       @RequestParam(required = false) String phone) {
        SysUser currentUser = getCurrentUserByCookie(request);
        // 兜底：Cookie 失效时用手机号查普通用户（role=2）
        if (currentUser == null && phone != null && !phone.isEmpty()) {
            currentUser = sysUserService.getOne(new QueryWrapper<SysUser>()
                    .eq("phone", phone)
                    .eq("role", 2));
        }
        if (currentUser == null) {
            return Result.unauthorized("登录态失效");
        }
        return Result.success("获取手机号成功", currentUser.getPhone());
    }

    // 3. 充值接口（修正：role=2 是普通用户）
    @PostMapping("/recharge")
    public Result<String> recharge(HttpServletRequest request,
                                   @RequestParam BigDecimal amount,
                                   @RequestParam(required = false) String phone) {
        try {
            SysUser currentUser = getCurrentUserByCookie(request);
            // 兜底：用手机号查普通用户（role=2）
            if (currentUser == null && phone != null && !phone.isEmpty()) {
                currentUser = sysUserService.getOne(new QueryWrapper<SysUser>()
                        .eq("phone", phone)
                        .eq("role", 2)); //
            }
            if (currentUser == null) {
                return Result.unauthorized("登录态失效，请确认手机号正确");
            }

            List<BigDecimal> allowAmounts = Arrays.asList(new BigDecimal("50"), new BigDecimal("100"), new BigDecimal("200"));
            if (!allowAmounts.contains(amount)) {
                return Result.error("仅支持50/100/200元充值");
            }

            QueryWrapper<MemberInfo> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", currentUser.getId());
            MemberInfo memberInfo = memberInfoService.getOne(wrapper);

            if (memberInfo == null) {
                memberInfo = new MemberInfo();
                memberInfo.setUserId(currentUser.getId());
                memberInfo.setTotalRecharge(amount);
                memberInfo.setBalance(amount);
                String initLevel = MemberLevelConstant.calculateLevel(amount);
                memberInfo.setMemberLevel(initLevel);
                memberInfo.setCurrentLevel(initLevel);
                memberInfoService.save(memberInfo);
            } else {
                BigDecimal newTotal = memberInfo.getTotalRecharge().add(amount);
                memberInfo.setBalance(memberInfo.getBalance().add(amount));
                memberInfo.setTotalRecharge(newTotal);
                String newLevel = MemberLevelConstant.calculateLevel(newTotal);
                memberInfo.setMemberLevel(newLevel);
                memberInfo.setCurrentLevel(newLevel);
                memberInfoService.updateById(memberInfo);
            }

            memberLevelService.autoUpgradeLevel(memberInfo.getId());

            RechargeRecord record = new RechargeRecord();
            record.setMemberId(memberInfo.getId());
            record.setRechargeAmount(amount);
            record.setRechargeTime(new Date());
            record.setOperator("用户自助充值");
            rechargeRecordService.save(record);

            return Result.success("充值成功，当前余额：" + memberInfo.getBalance() + "元，当前等级：" + memberInfo.getMemberLevel());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("充值失败：" + e.getMessage());
        }
    }

    // 查询消费记录接口
    @GetMapping("/consumeRecords")
    public Result<List<ConsumeRecord>> getConsumeRecords(HttpServletRequest request,
                                                         @RequestParam(required = false) String phone) { // 新增phone参数
        SysUser currentUser = getCurrentUserByCookie(request);
        if (currentUser == null && phone != null && !phone.isEmpty()) {
            currentUser = sysUserService.getOne(new QueryWrapper<SysUser>()
                    .eq("phone", phone)
                    .eq("role", 2));
        }
        if (currentUser == null) {
            return Result.unauthorized("登录态失效");
        }

        // ① 根据用户ID查询对应的会员ID
        QueryWrapper<MemberInfo> memberWrapper = new QueryWrapper<>();
        memberWrapper.eq("user_id", currentUser.getId());
        MemberInfo memberInfo = memberInfoService.getOne(memberWrapper);

        if (memberInfo == null) {
            return Result.success("暂无消费记录", new ArrayList<>());
        }

        // ② 根据会员ID查询消费记录（按时间倒序）
        QueryWrapper<ConsumeRecord> consumeWrapper = new QueryWrapper<>();
        consumeWrapper.eq("member_id", memberInfo.getId())
                .orderByDesc("consume_time");
        List<ConsumeRecord> consumeRecords = consumeRecordService.list(consumeWrapper);

        return Result.success("查询消费记录成功", consumeRecords);
    }

    // 修改密码接口
    @PostMapping("/updatePassword")
    public Result<String> updatePassword(HttpServletRequest request,
                                         @RequestParam String oldPassword,
                                         @RequestParam String newPassword) {
        // 1. 获取当前登录用户
        SysUser currentUser = getCurrentUserByCookie(request);
        if (currentUser == null) {
            return Result.unauthorized("登录态失效，请重新登录");
        }

        // 2. 校验原密码是否正确（复用PasswordUtils加密工具）
        String encryptOldPwd = PasswordUtils.encrypt(oldPassword);
        if (!currentUser.getPassword().equals(encryptOldPwd)) {
            return Result.error("原密码错误");
        }

        // 3. 校验新密码长度（与注册逻辑对齐）
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            return Result.error("新密码长度必须为6-20位");
        }

        // 4. 加密新密码，更新到数据库
        String encryptNewPwd = PasswordUtils.encrypt(newPassword);
        currentUser.setPassword(encryptNewPwd);
        boolean updateSuccess = sysUserService.updateById(currentUser);

        if (updateSuccess) {
            return Result.success("密码修改成功");
        } else {
            return Result.error("密码修改失败，请稍后重试");
        }
    }


    // 通用方法：从Cookie获取当前用户
    public SysUser getCurrentUserByCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        String phone = null;
        for (javax.servlet.http.Cookie cookie : request.getCookies()) {
            if ("userToken".equals(cookie.getName())) {
                try {
                    String[] cookieValue = cookie.getValue().split("_");
                    if (cookieValue.length > 0) {
                        phone = cookieValue[0]; // 这里是手机号，不是用户名！
                    }
                } catch (Exception e) {
                    return null;
                }
                break;
            }
        }
        if (phone == null) {
            return null;
        }
        // 用phone查询sys_user，和currentUser接口逻辑完全对齐
        return sysUserService.getOne(new QueryWrapper<SysUser>()
                .eq("phone", phone)
                .eq("role", 2));
    }
}