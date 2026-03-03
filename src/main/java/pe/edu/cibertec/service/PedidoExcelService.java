package pe.edu.cibertec.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.stereotype.Service;

import pe.edu.cibertec.entity.Pedido;

@Service
public class PedidoExcelService {

    public ByteArrayInputStream generarExcel(List<Pedido> pedidos) {

        try {

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Pedidos");

            Row header = sheet.createRow(0);

            header.createCell(0).setCellValue("ID Pedido");
            header.createCell(1).setCellValue("Cliente");
            header.createCell(2).setCellValue("Fecha");
            header.createCell(3).setCellValue("Total");
            header.createCell(4).setCellValue("Estado");

            int rowNum = 1;

            for (Pedido pedido : pedidos) {

                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(
                        pedido.getIdPedido()
                );

                row.createCell(1).setCellValue(
                        pedido.getUsuario().getEmail()
                );

                row.createCell(2).setCellValue(
                        pedido.getFecha().toString()
                );

                row.createCell(3).setCellValue(
                        pedido.getTotal().doubleValue()
                );

                row.createCell(4).setCellValue(
                        pedido.getEstado()
                );

            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            workbook.write(out);
            workbook.close();

            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("Error generando Excel");
        }

    }
}

