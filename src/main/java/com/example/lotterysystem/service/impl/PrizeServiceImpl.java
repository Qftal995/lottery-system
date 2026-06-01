package com.example.lotterysystem.service.impl;

import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.controller.param.CreatePrizeParam;
import com.example.lotterysystem.controller.param.PageParam;
import com.example.lotterysystem.dao.dataobject.PrizeDO;
import com.example.lotterysystem.dao.mapper.PrizeMapper;
import com.example.lotterysystem.service.PictureService;
import com.example.lotterysystem.service.PrizeService;
import com.example.lotterysystem.service.dto.PageListDTO;
import com.example.lotterysystem.service.dto.PrizeDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class PrizeServiceImpl implements PrizeService {
    @Autowired
    private PictureService pictureService;
    @Autowired
    private PrizeMapper prizeMapper;

    @Override
    public Long createPrize(CreatePrizeParam param, MultipartFile picFile) {

        //上传图片
        String fileName = pictureService.savePicture(picFile);
        //存库
        PrizeDO prizeDo = new PrizeDO();
        prizeDo.setName(param.getPrizeName());
        prizeDo.setDescription(param.getDescription());
        prizeDo.setImageUrl(fileName);
        prizeDo.setPrice(param.getPrice());
        prizeMapper.insert(prizeDo);
        return prizeDo.getId();



    }

    @Override
    public PageListDTO<PrizeDTO> findPrizeList(PageParam param) {
        //总量
        int total = prizeMapper.count();
        //查询当前页列表
        List<PrizeDTO>  prizeDTOList =new ArrayList<>();
        List<PrizeDO> prizeDOList = prizeMapper.selectPrizeList(param.offset(),param.getPageSize());
        for (PrizeDO prizeDO : prizeDOList) {
            PrizeDTO prizeDTO = new PrizeDTO();
            prizeDTO.setPrizeId(prizeDO.getId());
            prizeDTO.setName(prizeDO.getName());
            prizeDTO.setDescription(prizeDO.getDescription());
            prizeDTO.setImageUrl(prizeDO.getImageUrl());
            prizeDTO.setPrice(prizeDO.getPrice());
            prizeDTOList.add(prizeDTO);
        }
        return new PageListDTO<>(total, prizeDTOList);

    }

    @Override
    public void deletePrize(Long prizeId) {
        if (prizeId == null) {
            throw new ServiceException(ServiceErrorCodeConstants.DELETE_PRIZE_ID_IS_EMPTY);
        }
        // 检查奖品是否存在
        PrizeDO prizeDO = prizeMapper.selectById(prizeId);
        if (prizeDO == null) {
            throw new ServiceException(ServiceErrorCodeConstants.PRIZE_NOT_EXIST);
        }
        // 删除奖品
        prizeMapper.deleteById(prizeId);
    }
}
