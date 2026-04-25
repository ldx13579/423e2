package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.dto.ExchangeDTO;
import com.garbage.entity.ExchangeRecord;

public interface ExchangeRecordService extends IService<ExchangeRecord> {
    
    ExchangeRecord exchangeProduct(ExchangeDTO dto);
    
    Page<ExchangeRecord> getUserExchangeRecord(Long userId, Integer pageNum, Integer pageSize);
    
    ExchangeRecord getExchangeDetail(Long id);
    
    boolean updateExchangeStatus(Long id, Integer status, String remark);
}
