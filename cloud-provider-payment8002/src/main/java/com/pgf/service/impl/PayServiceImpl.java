package com.pgf.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pgf.entity.Pay;
import com.pgf.request.PayRequest;
import com.pgf.service.PayService;
import com.pgf.mapper.PayMapper;
import com.pgf.vo.PayVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 支付交易表service实现
 *
 * @author pangf
 * @date 2024-06-20 18:01
 */
@Service
public class PayServiceImpl extends ServiceImpl<PayMapper, Pay>
    implements PayService{

    @Override
    public List<PayVO> listByPage(PayRequest request) {
        LambdaQueryWrapper<Pay> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Pay::getPayNo,request.getPayNo());

        List<Pay> list = baseMapper.selectList(wrapper);
        List<PayVO> listVo = new ArrayList<>();
        for (Pay pay : list) {
            PayVO vo = new PayVO();
            BeanUtils.copyProperties(pay, vo);
            listVo.add(vo);
        }
        return listVo;
    }
}




