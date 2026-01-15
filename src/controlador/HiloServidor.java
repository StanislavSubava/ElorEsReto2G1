package controlador;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;





public class HiloServidor extends Thread {

    private Socket conx;

    public HiloServidor(Socket conx) {
        this.conx = conx;
    }

    @Override
    public void run() {
        try {
            DataInputStream entrd = new DataInputStream(conx.getInputStream());
            DataOutputStream sld = new DataOutputStream(conx.getOutputStream());

            while (true) {
                String operacion = entrd.readUTF();

                if (operacion.equals("LOGIN")) {
                    /*String usuHash = entrd.readUTF();
                    String passHash = entrd.readUTF();*/
                    String usu= entrd.readUTF();
                    String pass = entrd.readUTF();                    
                    int resultado = validarUsuarioSinHash(usu, pass);
                    sld.writeInt(resultado);
                    sld.flush();
                }
            }

        } catch (Exception e) {
            System.out.println("Cliente desconectado");
        }
    }
    private boolean validarUsuario(String usuHash, String passHash) {
    	System.out.println("Cifr" + usuHash + " " + passHash);
        String sql = "SELECT username, password FROM users WHERE username = ? AND password = ?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuHash);
            ps.setString(2, passHash);

            ResultSet rs = ps.executeQuery();

      
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
    
    


    private int validarUsuarioSinHash(String usuario, String password) {
    	
    	String sql = "SELECT tipo_id FROM users WHERE username = ? AND password = ?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int tipo = rs.getInt("tipo_id");

                if (tipo == 4) {
                    return 2; // alumno
                }

                return 1; // profesor
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0; // credenciales incorrectas
    }

    	
    	
    	
    	
    }
