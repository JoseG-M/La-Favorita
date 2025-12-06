
package conexionBD;

import br.com.adilson.util.Extenso;
import br.com.adilson.util.PrinterMatrix;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.swing.JOptionPane;

public class ImpresoraTicket {
    
    public static void imprimir (String dato) {
        
        try{                    
            PrinterMatrix printer = new PrinterMatrix();       
            Extenso e= new Extenso();      
            e.setNumber(80.85);        
            printer.setOutSize(2, 32);                
    //        printer.printCharAtCol(1, 1, 32, "-");      
            printer.printTextWrap(1, 1, 1, 32, dato );
            
            printer.toFile("impresion.txt");       
            FileInputStream inputStream=null;       
            try{
                inputStream= new FileInputStream("impresion.txt");
            }catch (FileNotFoundException ex){
                ex.printStackTrace();           
            }

            if (inputStream==null) {
                return;
            }      
           DocFlavor docFormat= DocFlavor.INPUT_STREAM.AUTOSENSE;       
           Doc document = new SimpleDoc (inputStream,docFormat,null);     
           PrintRequestAttributeSet attributeset= new HashPrintRequestAttributeSet();     
           PrintService defaultPrintService = PrintServiceLookup.lookupDefaultPrintService();     
            if (defaultPrintService!=null) {
                DocPrintJob printJob= defaultPrintService.createPrintJob();
                try{
                    printJob.print(document, attributeset);

                }catch (Exception ee){
                    ee.printStackTrace();
                }
            }else{
                JOptionPane.showMessageDialog(null, "No hay impresora");
               
                //System.err.println("No hay impresora");
            }
            
        }catch (Exception ed){
            JOptionPane.showMessageDialog(null, "Hay un error con la impresora");
            
        }
       
    }
    
    public void imprimirTicket(List<String> nombreProductoList, List<Integer> cantidadList, List<Double> precioList, String fecha,String total, String pago, String cambio){
        try{
         imprimir ("   MISCELANEA 'LA FAVORITA'   ");
         imprimir ("FECHA: "+fecha);
         imprimir ("Producto             Precio");
         
        int indice=nombreProductoList.size();
        
        for (int i = 0; i < indice; i++) {
            String dato=cortarCadena(nombreProductoList.get(i));
            String separador=agregarSeparador(dato);
            double precio=precioList.get(i);
            int cantidad=cantidadList.get(i);
            imprimir(dato+separador+">$"+precio+"  "+cantidad+"x");
            
        }
        
        imprimir ("TOTAL: $"+total);
        imprimir ("SU PAGO: $"+pago);
         imprimir ("SU CAMBIO: $"+cambio);
         imprimir ("    ¡GRACIAS POR SU COMPRA!    ");
         imprimir ("");
        
        }catch(Exception e){
                
        }
    }
    
        public static String cortarCadena(String str) {
            int length=16;
        if (str == null || str.length() <= length) {
            return str;
        }
        return str.substring(0, length);
    }
    
    public static String agregarSeparador(String lista){
        int contador =16-lista.length();
        String c="-";
         
        if (contador <=17) {
            for (int i = 0; i < contador; i++) {
                c=c+"-";                
            }
            
        }

     return c;   
    }
    
    public static void main(String[] args) {
                // Crear una instancia de SimpleDateFormat con el formato deseado
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        
        // Obtener la fecha y hora actuales
        Date fechaActual = new Date();
        
        // Formatear la fecha
        String fechaFormateada = formatter.format(fechaActual);

        
    }
    }
    
    
    

