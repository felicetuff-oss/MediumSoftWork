package com.library.management.service;

import com.library.management.BusinessException;
import com.library.management.mapper.ReaderMapper;
import com.library.management.model.AppModels;
import com.library.management.model.Reader;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReaderService {

  private final ReaderMapper readerMapper;

  public ReaderService(ReaderMapper readerMapper) {
    this.readerMapper = readerMapper;
  }

  public List<Reader> listReaders(String keyword) {
    if (keyword != null) {
      keyword = keyword.trim();
      if (keyword.isEmpty()) {
        keyword = null;
      }
    }
    return readerMapper.findAll(keyword);
  }

  public Reader addReader(AppModels.ReaderRequest request) {
    String phone = request.getPhone().trim();
    if (readerMapper.findByPhone(phone) != null) {
      throw new BusinessException("\u8054\u7cfb\u7535\u8bdd\u5df2\u5b58\u5728\u3002");
    }

    Reader reader = new Reader();
    reader.setName(request.getName().trim());
    reader.setPhone(phone);
    reader.setStatus("\u6b63\u5e38");
    readerMapper.insert(reader);
    return reader;
  }

  public void updateReader(Long id, AppModels.ReaderRequest request) {
    Reader reader = readerMapper.findById(id);
    if (reader == null) {
      throw new BusinessException("\u8bfb\u8005\u4e0d\u5b58\u5728\u3002");
    }

    String phone = request.getPhone().trim();
    Reader duplicate = readerMapper.findByPhone(phone);
    if (duplicate != null && !duplicate.getId().equals(id)) {
      throw new BusinessException("\u8054\u7cfb\u7535\u8bdd\u5df2\u5b58\u5728\u3002");
    }

    reader.setName(request.getName().trim());
    reader.setPhone(phone);
    readerMapper.update(reader);
  }

  public void disableReader(Long id) {
    if (readerMapper.findById(id) == null) {
      throw new BusinessException("\u8bfb\u8005\u4e0d\u5b58\u5728\u3002");
    }
    readerMapper.updateStatus(id, "\u5df2\u7981\u7528");
  }

  public void enableReader(Long id) {
    if (readerMapper.findById(id) == null) {
      throw new BusinessException("\u8bfb\u8005\u4e0d\u5b58\u5728\u3002");
    }
    readerMapper.updateStatus(id, "\u6b63\u5e38");
  }

  public void deleteReader(Long id) {
    if (readerMapper.findById(id) == null) {
      throw new BusinessException("\u8bfb\u8005\u4e0d\u5b58\u5728\u3002");
    }

    try {
      readerMapper.deleteById(id);
    } catch (DataIntegrityViolationException exception) {
      throw new BusinessException("\u8be5\u8bfb\u8005\u5df2\u6709\u501f\u9605\u8bb0\u5f55\uff0c\u4e0d\u80fd\u76f4\u63a5\u5220\u9664\u3002");
    }
  }
}
