package org.example.wms.dto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class CompleteTaskDTO {
  private Long taskId;
  private Long binId;
  private List<TrayInfoDTO> trays;

  public Long getTaskId() {
    return taskId;
  }

  public void setTaskId(Long taskId) {
    this.taskId = taskId;
  }

  public Long getBinId() {
    return binId;
  }

  public void setBinId(Long binId) {
    this.binId = binId;
  }

  public List<TrayInfoDTO> getTrays() {
    return trays;
  }

  public void setTrays(List<TrayInfoDTO> trays) {
    this.trays = trays;
  }

  public static class TrayInfoDTO {
    private String trayNo;
    private BigDecimal quantity;
    private Date productionDate;

    public String getTrayNo() {
      return trayNo;
    }

    public void setTrayNo(String trayNo) {
      this.trayNo = trayNo;
    }

    public BigDecimal getQuantity() {
      return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
      this.quantity = quantity;
    }

    public Date getProductionDate() {
      return productionDate;
    }

    public void setProductionDate(Date productionDate) {
      this.productionDate = productionDate;
    }
  }
}
