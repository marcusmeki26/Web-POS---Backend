package com.project.webpos.Mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.project.webpos.Entity.TenderType;
import com.project.webpos.Record.TenderTypeRespone;

@Mapper(componentModel = "spring")
public interface TenderTypeMapper {
  TenderTypeRespone toReponseDto(TenderType tenderType);
  List<TenderTypeRespone> toReponseListDto(List<TenderType> tenderType);
}