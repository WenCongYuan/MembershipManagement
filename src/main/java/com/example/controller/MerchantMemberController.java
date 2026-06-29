package com.example.controller;

import com.example.common.Result;
import com.example.constant.MemberLevelConstant;
import com.example.entity.MemberInfo;
import com.example.entity.SysUser;
import com.example.mapper.MemberInfoMapper;
import com.example.service.MemberInfoService;
import com.example.service.MemberLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家端-会员信息管理控制器
 */
@RestController
@RequestMapping("/merchant/member")
@RequiredArgsConstructor
public class MerchantMemberController {

    private final MemberInfoService memberInfoService;
    private final MemberInfoMapper memberInfoMapper;


    /**
     * 新增会员接口（核心修复：接收姓名/手机号/余额/等级，拆分到sys_user和member_info）
     */
    @PostMapping("/add")
    public Result addMember(@RequestBody MemberInfo memberInfo) {
        // 打印请求参数，排查问题
        System.out.println("Controller收到的会员参数：" + memberInfo);
        // 1. 提取手机号到sysUser
        SysUser sysUser = new SysUser();
        // 前端传参调整：新增会员时传phone字段，这里接收
        sysUser.setPhone(memberInfo.getName() != null ? memberInfo.getName() : "");
        // 2. 基础参数校验
        if (!StringUtils.hasText(memberInfo.getName()) || !StringUtils.hasText(sysUser.getPhone())) {
            return new Result(400, "新增会员失败（姓名/手机号不能为空）", null);
        }
        // 3. 调用Service新增（先创建sys_user，再关联member_info）
        boolean success = memberInfoService.addMember(memberInfo, sysUser);
        if (success) {
            return new Result(200, "新增会员成功", null);
        } else {
            return new Result(400, "新增会员失败（参数错误）", null);
        }
    }

    /**
     * 查询所有会员列表接口
     */
    @GetMapping("/list")
    public Result getAllMembers() {
        List<MemberInfo> memberList = memberInfoService.getAllMembers();
        return new Result(200, "查询会员列表成功", memberList);
    }
    /**
     * 修改会员信息
     * 请求方式：POST
     * 请求体：JSON格式（包含要修改的字段+会员ID）
     */
    @PostMapping("/update")
    public Result updateMember(@RequestBody MemberInfo memberInfo) {
        boolean success = memberInfoService.updateMemberInfo(memberInfo);
        if (success) {
            return new Result(200, "会员信息修改成功", null);
        } else {
            return new Result(400, "修改失败（会员不存在/参数错误）", null);
        }
    }

    /**
     * 逻辑删除会员
     * 请求方式：GET/POST
     * 参数：memberId（路径参数）
     */
    @GetMapping("/delete/{memberId}")
    public Result deleteMember(@PathVariable Long memberId) {
        boolean success = memberInfoService.deleteMember(memberId);
        if (success) {
            return new Result(200, "会员删除成功", null);
        } else {
            return new Result(400, "删除失败（会员不存在）", null);
        }
    }

    /**
     * 手动修改会员等级
     * 请求体：{memberId: 1, level: "银卡会员"}
     */
    @PostMapping("/updateLevel")
    public Result updateMemberLevel(@RequestBody MemberLevelDTO levelDTO) {
        // 1. 校验参数
        if (levelDTO.getMemberId() == null || !StringUtils.hasText(levelDTO.getLevel())) {
            return new Result(400, "修改失败：会员ID/等级不能为空", null);
        }
        // 2. 校验等级是否合法
        if (!levelDTO.getLevel().equals(MemberLevelConstant.LEVEL_NORMAL) &&
                !levelDTO.getLevel().equals(MemberLevelConstant.LEVEL_SILVER) &&
                !levelDTO.getLevel().equals(MemberLevelConstant.LEVEL_GOLD)) {
            return new Result(400, "修改失败：等级只能是【普通会员/银卡会员/金卡会员】", null);
        }
        // 3. 更新等级
        int updateCount = memberInfoMapper.updateMemberLevel(levelDTO.getMemberId(), levelDTO.getLevel());
        if (updateCount > 0) {
            return new Result(200, "会员等级修改成功", null);
        } else {
            return new Result(400, "修改失败：会员不存在", null);
        }
    }

    // 新增等级修改DTO
    public static class MemberLevelDTO {
        private Long memberId;
        private String level;

        // getter/setter
        public Long getMemberId() { return memberId; }
        public void setMemberId(Long memberId) { this.memberId = memberId; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
    }
}