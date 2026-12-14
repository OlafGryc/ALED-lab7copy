package es.upm.dit.aled.lab7;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;



/**
 * Servlet implementation class Alta
 */
@WebServlet("/alta")
public class Alta extends HttpServlet {

    @Override
    public void init() {
    	if(getServletContext().getAttribute("repo") == null )
    		getServletContext().setAttribute("repo", new PacienteRepository(getServletContext()));
    	//repo es una nueva variable que el servlet crea para tener guardado el PacienteRepository en la memoria del contexto del Servlet
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    InputStream file = getServletContext().getResourceAsStream("/alta.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);

		String pagina = "", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;
		
		
		PrintWriter out = response.getWriter();
		response.setContentType("text/html");
		out.println(pagina);
		out.close();
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//TODO		
		
		// Recuperamos los valores de los parametros enviados:
		String nombre = request.getParameter("nombre");
		String apellidos = request.getParameter("apellidos");
		String dni = request.getParameter("dni");
		
		// Creamos un paciente con los datos recuperados
		Paciente patient = new Paciente(nombre, apellidos, dni);
	
		// Recuperamos la pagina de Alta para volver a enviarla con un mensaje de exito o error
		InputStream file = getServletContext().getResourceAsStream("/alta.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		
		String pagina = "", linea;
		
		while((linea =html.readLine()) != null) {
			pagina+=linea;
		}
		html.close();
		
		// Comprobamos si el paciente ya está registrado en el sistema
		
		// 1. Recuperamos el PacienteRepository
		PacienteRepository pr = (PacienteRepository) getServletContext().getAttribute("repo");
		
		// 2. Comprobamos si el paciente ya existe y actualizamos la pagina
		if(pr.findByDni(dni) != null) {
			pagina = pagina.replace("<h2></h2>", "<h2 id = 'error'>Este paciente ya existe.</h2>");
		} else {
			pr.addPaciente(patient);
			pagina = pagina.replace("<h2></h2>", "<h2 style='color: green'>Paciente guardado con éxito.</h2>");
		}
		
		// 3. Definimos el content-type y escribimos la pagina en la respuesta
		response.setContentType("text/html; charset=UTF-8");
		PrintWriter out = response.getWriter();
		out.println(pagina);
		out.close();
	}
}
