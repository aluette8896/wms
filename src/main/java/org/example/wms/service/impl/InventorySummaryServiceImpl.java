package org.example.wms.service.impl;

import org.example.wms.entity.InventorySummary;
import org.example.wms.entity.InventoryBatch;
import org.example.wms.entity.InventoryBin;
import org.example.wms.entity.ProdSku;
import org.example.wms.entity.Warehouse;
import org.example.wms.entity.WarehouseZone;
import org.example.wms.entity.WarehouseBin;
import org.example.wms.mapper.InventorySummaryMapper;
import org.example.wms.mapper.InventoryBatchMapper;
import org.example.wms.mapper.InventoryBinMapper;
import org.example.wms.mapper.ProdSkuMapper;
import org.example.wms.mapper.WarehouseMapper;
import org.example.wms.mapper.WarehouseZoneMapper;
import org.example.wms.mapper.WarehouseBinMapper;
import org.example.wms.service.InventorySummaryService;
import org.example.wms.service.InventoryBatchService;
import org.example.wms.service.InventoryBinService;
import org.example.wms.dto.StorageQueryDto;
import org.example.wms.vo.InventoryDetailVO;
import org.example.wms.vo.InventoryBatchDetailVO;
import org.example.wms.vo.InventoryBinDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class InventorySummaryServiceImpl implements InventorySummaryService {

    @Autowired
    private InventorySummaryMapper inventorySummaryMapper;

    @Autowired
    private InventoryBatchMapper inventoryBatchMapper;

    @Autowired
    private InventoryBinMapper inventoryBinMapper;

    @Autowired
    private ProdSkuMapper prodSkuMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private WarehouseZoneMapper warehouseZoneMapper;

    @Autowired
    private WarehouseBinMapper warehouseBinMapper;

    @Autowired
    private InventoryBatchService inventoryBatchService;

    @Autowired
    private InventoryBinService inventoryBinService;

    @Override
    public int insert(InventorySummary record) {
        return inventorySummaryMapper.insert(record);
    }

    @Override
    public int insertSelective(InventorySummary record) {
        return inventorySummaryMapper.insertSelective(record);
    }

    @Override
    public InventorySummary selectByPrimaryKey(Long id) {
        return inventorySummaryMapper.selectByPrimaryKey(id);
    }

    @Override
    public InventorySummary selectBySkuId(Long skuId) {
        return inventorySummaryMapper.selectBySkuId(skuId);
    }

    @Override
    public int updateByPrimaryKeySelective(InventorySummary record) {
        return inventorySummaryMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(InventorySummary record) {
        return inventorySummaryMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return inventorySummaryMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<InventorySummary> selectAll() {
        return inventorySummaryMapper.selectAll();
    }

    @Override
    public List<InventorySummary> selectByCondition(InventorySummary condition) {
        return inventorySummaryMapper.selectByCondition(condition);
    }

    @Override
    public byte[] exportInventoryData(InventorySummary condition) {
        try {
            List<InventorySummary> inventoryList = selectByCondition(condition);
            if (inventoryList == null || inventoryList.isEmpty()) {
                inventoryList = selectAll();
            }

            // 创建Excel工作簿
            org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("库存数据");

            // 创建标题行
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = { "ID", "SKU ID", "产品名称", "总数量", "可用数量", "冻结数量", "更新时间" };
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                // 设置标题样式
                org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
                org.apache.poi.ss.usermodel.Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                style.setFillForegroundColor(
                        org.apache.poi.hssf.util.HSSFColor.HSSFColorPredefined.LIGHT_YELLOW.getIndex());
                style.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
                cell.setCellStyle(style);
            }

            // 填充数据行
            int rowNum = 1;
            for (InventorySummary inventory : inventoryList) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(inventory.getId() != null ? inventory.getId() : 0);
                row.createCell(1).setCellValue(inventory.getSkuId() != null ? inventory.getSkuId() : 0);
                row.createCell(2).setCellValue("产品" + inventory.getSkuId()); // 假设产品名称为"产品+SKU ID"
                row.createCell(3)
                        .setCellValue(inventory.getTotalQty() != null ? inventory.getTotalQty().doubleValue() : 0);
                row.createCell(4).setCellValue(
                        inventory.getAvailableQty() != null ? inventory.getAvailableQty().doubleValue() : 0);
                row.createCell(5)
                        .setCellValue(inventory.getFrozenQty() != null ? inventory.getFrozenQty().doubleValue() : 0);
                row.createCell(6)
                        .setCellValue(inventory.getUpdateTime() != null ? inventory.getUpdateTime().toString() : "");
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 将工作簿写入字节数组
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0];
        }
    }

    @Override
    public List<InventoryDetailVO> getInventoryDetails(StorageQueryDto queryDto) {
        List<InventorySummary> inventorySummaries = inventorySummaryMapper.selectAll();
        List<InventoryDetailVO> result = new ArrayList<>();

        for (InventorySummary summary : inventorySummaries) {
            // 获取SKU信息
            ProdSku sku = prodSkuMapper.selectByPrimaryKey(summary.getSkuId());
            if (sku == null) {
                continue;
            }

            // 应用过滤条件
            if (queryDto != null) {
                if (queryDto.getSku() != null && !queryDto.getSku().equals(sku.getSkuCode())) {
                    continue;
                }
                if (queryDto.getProductName() != null && !sku.getProdNameEng().contains(queryDto.getProductName()) &&
                        !sku.getProdNameChn().contains(queryDto.getProductName())) {
                    continue;
                }
            }

            // 创建SKU层级的库存详情
            InventoryDetailVO skuDetail = new InventoryDetailVO();
            skuDetail.setSkuId(sku.getId());
            skuDetail.setSku(sku.getSkuCode());
            skuDetail.setProductNameEn(sku.getProdNameEng());
            skuDetail.setProductNameZh(sku.getProdNameChn());
            skuDetail.setTotalQty(summary.getTotalQty());
            skuDetail.setAvailableQty(summary.getAvailableQty());
            skuDetail.setFrozenQty(summary.getFrozenQty());

            // 获取批次信息
            List<InventoryBatch> batches = inventoryBatchService.selectBySkuId(sku.getId());
            List<InventoryBatchDetailVO> batchDetails = new ArrayList<>();

            for (InventoryBatch batch : batches) {
                // 应用过滤条件
                if (queryDto != null) {
                    if (queryDto.getWarehouseId() != null
                            && !queryDto.getWarehouseId().equals(batch.getWarehouseId())) {
                        continue;
                    }
                    if (queryDto.getBatchNo() != null && !batch.getBatchNo().contains(queryDto.getBatchNo())) {
                        continue;
                    }
                }

                // 创建批次层级的库存详情
                InventoryBatchDetailVO batchDetail = new InventoryBatchDetailVO();
                batchDetail.setBatchId(batch.getId());
                batchDetail.setBatchNo(batch.getBatchNo());
                batchDetail.setWarehouseId(batch.getWarehouseId());
                batchDetail.setTotalQty(batch.getTotalQty());
                batchDetail.setAvailableQty(batch.getAvailableQty());
                batchDetail.setFrozenQty(batch.getFrozenQty());

                // 获取仓库信息
                Warehouse warehouse = warehouseMapper.selectByPrimaryKey(batch.getWarehouseId());
                if (warehouse != null) {
                    batchDetail.setWarehouseName(warehouse.getWarehouseName());
                }

                // 获取库位信息
                List<InventoryBin> bins = inventoryBinService.selectByBatchId(batch.getId());
                List<InventoryBinDetailVO> binDetails = new ArrayList<>();

                for (InventoryBin inventoryBin : bins) {
                    // 获取库位详细信息
                    WarehouseBin warehouseBin = warehouseBinMapper.selectByCode(inventoryBin.getBinId());
                    if (warehouseBin == null) {
                        continue;
                    }

                    // 应用过滤条件
                    if (queryDto != null) {
                        if (queryDto.getBinName() != null
                                && !warehouseBin.getBinName().contains(queryDto.getBinName())) {
                            continue;
                        }
                    }

                    // 创建库位层级的库存详情
                    InventoryBinDetailVO binDetail = new InventoryBinDetailVO();
                    binDetail.setBinId(warehouseBin.getId());
                    binDetail.setBinName(warehouseBin.getBinName());
                    binDetail.setBatchNo(batch.getBatchNo());
                    binDetail.setQty(inventoryBin.getTotalQty());
                    binDetail.setWarehouseName(batchDetail.getWarehouseName());

                    // 获取库区信息
                    WarehouseZone zone = warehouseZoneMapper.selectByPrimaryKey(warehouseBin.getZoneId());
                    if (zone != null) {
                        binDetail.setZoneName(zone.getZoneName());
                    }

                    binDetails.add(binDetail);
                }

                batchDetail.setBins(binDetails);
                batchDetails.add(batchDetail);
            }

            skuDetail.setBatches(batchDetails);
            result.add(skuDetail);
        }

        return result;
    }

    @Override
    public byte[] exportInventoryDetails(StorageQueryDto queryDto) {
        try {
            List<InventoryDetailVO> inventoryDetails = getInventoryDetails(queryDto);
            if (inventoryDetails == null || inventoryDetails.isEmpty()) {
                return new byte[0];
            }

            // 创建Excel工作簿
            org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("库存详情");

            // 创建标题行
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = { "SKU", "产品名称(英)", "产品名称(中)", "仓库", "批次", "库区", "库位", "数量" };
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                // 设置标题样式
                org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
                org.apache.poi.ss.usermodel.Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                style.setFillForegroundColor(
                        org.apache.poi.hssf.util.HSSFColor.HSSFColorPredefined.LIGHT_YELLOW.getIndex());
                style.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
                cell.setCellStyle(style);
            }

            // 填充数据行
            int rowNum = 1;
            for (InventoryDetailVO skuDetail : inventoryDetails) {
                for (InventoryBatchDetailVO batchDetail : skuDetail.getBatches()) {
                    for (InventoryBinDetailVO binDetail : batchDetail.getBins()) {
                        org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                        row.createCell(0).setCellValue(skuDetail.getSku());
                        row.createCell(1).setCellValue(skuDetail.getProductNameEn());
                        row.createCell(2).setCellValue(skuDetail.getProductNameZh());
                        row.createCell(3).setCellValue(binDetail.getWarehouseName());
                        row.createCell(4).setCellValue(binDetail.getBatchNo());
                        row.createCell(5).setCellValue(binDetail.getZoneName());
                        row.createCell(6).setCellValue(binDetail.getBinName());
                        row.createCell(7)
                                .setCellValue(binDetail.getQty() != null ? binDetail.getQty().doubleValue() : 0);
                    }
                }
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 将工作簿写入字节数组
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0];
        }
    }
}
