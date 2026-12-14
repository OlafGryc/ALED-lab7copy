package es.upm.dit.aled.lab7.baja;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import es.upm.dit.aled.lab7.Paciente;
import es.upm.dit.aled.lab7.PacienteRepository;

/**
 * Servlet implementation class Baja
 */
@WebServlet("/baja")
public class Baja extends HttpServlet {
	
	@Override
	public void init() {
		if(getServletContext().getAttribute("repo") == null) {
			getServletContext().setAttribute("repo", new PacienteRepository(getServletContext()));
		}
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	
		// Tenemos que incluir en el desplegable todos los pacientes
		String pagina = generarPagina();
		pagina = pagina.replace("<option></option>", generarStringDesplegable());
		PrintWriter out = response.getWriter();
		
	}
	
	public String generarStringDesplegable() {
		PacienteRepository pr = (PacienteRepository) getServletContext().getAttribute("repo");
		
		String opcionesAIncluir ="";
		for (Paciente paciente : pr.getPacientes()) {
			opcionesAIncluir += "\n<option value = '" + paciente.getDni() + "'>" + paciente.getNombre() + " " + paciente.getApellido() + "</option>";
		}
		
		return opcionesAIncluir;
	}
	
	public String generarPagina() throws ServletException, IOException {
		InputStream file = getServletContext().getResourceAsStream("/baja.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		
		String pagina = "", linea;
		
		while((linea = html.readLine()) != null) {
			pagina += linea;
		}
		html.close();
		return pagina;
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		PacienteRepository pr = (PacienteRepository) getServletContext().getAttribute("repo");

		String dniEliminado = request.getParameter("paciente");
		System.out.println("dupa");
		System.out.println(dniEliminado);
		String mensaje = "";
		
		if(pr.findByDni(dniEliminado) == null) {
			mensaje = "<h2>El paciente no existe</h2>";
		} else {
			pr.removePaciente(dniEliminado);
			mensaje = "<h2>El se ha eliminado con exito.</h2>";
		}
		
		String pagina = generarPagina();
		pagina = pagina.replace("<option></option>", generarStringDesplegable());
		pagina = pagina.replace("<h2></h2>", mensaje);

		PrintWriter out = response.getWriter();
		out.println(pagina);
		out.close();
	}

}
