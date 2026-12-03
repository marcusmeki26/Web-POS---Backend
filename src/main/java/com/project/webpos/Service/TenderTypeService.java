package com.project.webpos.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.project.webpos.Mapper.TenderTypeMapper;
import com.project.webpos.Record.TenderTypeRespone;
import com.project.webpos.Repository.TenderTypeRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class TenderTypeService {
  private final TenderTypeRepository tenderTypeRepository;
  private final TenderTypeMapper tenderTypeMapper;

  /**
   * Handles retrieval operation of all tender type records.
   * @return an object of {@code List<TenderTypeResponse}.
   */
  public List<TenderTypeRespone> getTenderTypes(){
    return tenderTypeMapper.toReponseListDto(tenderTypeRepository.findAll());
  }
}
