package com.library.management.service;

import com.library.management.model.AppModels;
import com.library.management.mapper.DashboardMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

  private final DashboardMapper dashboardMapper;

  public DashboardService(DashboardMapper dashboardMapper) {
    this.dashboardMapper = dashboardMapper;
  }

  public AppModels.DashboardSummary getSummary() {
    AppModels.DashboardSummary response = new AppModels.DashboardSummary();
    response.setTotalBooks(dashboardMapper.countBooks());
    response.setInStock(dashboardMapper.sumAvailableStock());
    response.setBorrowed(dashboardMapper.countBorrowedRecords());
    response.setReaders(dashboardMapper.countReaders());
    return response;
  }

  public List<AppModels.DashboardRecentBorrow> getRecentBorrows() {
    return dashboardMapper.findRecentBorrows();
  }
}

