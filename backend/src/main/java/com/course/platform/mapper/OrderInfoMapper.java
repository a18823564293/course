package com.course.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.platform.enums.OrderStatus;
import com.course.platform.model.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {

    @Update("""
            UPDATE order_info
            SET status = #{targetStatus},
                pay_channel = #{payChannel},
                pay_trade_no = #{payTradeNo},
                paid_at = #{paidAt},
                remark = #{remark}
            WHERE id = #{id}
              AND status = 'PENDING'
              AND deleted = 0
            """)
    int transitionFromPending(@Param("id") Long id,
                              @Param("targetStatus") OrderStatus targetStatus,
                              @Param("payChannel") String payChannel,
                              @Param("payTradeNo") String payTradeNo,
                              @Param("paidAt") LocalDateTime paidAt,
                              @Param("remark") String remark);
}
