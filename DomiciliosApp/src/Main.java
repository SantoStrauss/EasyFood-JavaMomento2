import controller.DomiciliosController;

/**
 * Clase principal del Sistema de Gestión de Domicilios
 * Proyecto desarrollado con arquitectura por capas orientada al dominio
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public class Main {
    
    public static void main(String[] args) {
        mostrarBanner();
        
        try {
            // Iniciar el controlador principal
            DomiciliosController controller = new DomiciliosController();
            controller.iniciar();
            
        } catch (Exception e) {
            System.err.println("❌ Error crítico en el sistema: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n👋 Sistema finalizado. ¡Hasta pronto!");
    }
    
    /**
     * Muestra el banner de inicio del sistema
     */
    private static void mostrarBanner() {
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                               ║");
        System.out.println("║        🛵  SISTEMA DE GESTIÓN DE DOMICILIOS  🍕              ║");
        System.out.println("║                                                               ║");
        System.out.println("║        Tipo Rappi - Entrega a Domicilio                      ║");
        System.out.println("║                                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("🏗️  Arquitectura: Por capas orientada al dominio");
        System.out.println("📦 Patrones: Singleton, Factory");
        System.out.println("✅ Principios: SOLID");
        System.out.println("☕ Tecnología: Java 21 - Amazon Corretto JDK");
        System.out.println();
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println();
    }
}
