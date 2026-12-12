import SwiftUI

/// Pantalla que explica la app y el Premium. Sale sola al abrir la app en tres momentos:
/// la primera vez, cuando quedan 2 días de prueba y cuando la prueba ha terminado (una vez cada una).
enum Bienvenida: Int, Identifiable {
    var id: Int { rawValue }

    case inicio = 1, acaba, terminada

    private static let clave = "bienvenidaMostrada"

    /// La que toca enseñar ahora, o nil. Con Premium no sale nunca.
    static func pendiente(premium: Bool, diasDePrueba dias: Int) -> Bienvenida? {
        guard !premium else { return nil }
        let toca: Bienvenida = dias == 0 ? .terminada : (dias <= 2 ? .acaba : .inicio)
        return UserDefaults.standard.integer(forKey: clave) < toca.rawValue ? toca : nil
    }

    func marcarVista() {
        UserDefaults.standard.set(rawValue, forKey: Self.clave)
    }
}

struct PantallaBienvenida: View {
    let etapa: Bienvenida
    let dias: Int
    /// Cierra esta pantalla y abre la de compra de Premium.
    let verPremium: () -> Void
    @Environment(\.dismiss) private var cerrar

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                Image(systemName: etapa == .inicio ? "car.fill" : "star.fill")
                    .font(.system(size: 44))
                    .foregroundColor(.accentColor)
                    .padding(.top, 24)
                Text(titulo).font(.largeTitle.weight(.bold))
                Text(entrada).foregroundColor(.secondary)

                punto("speaker.wave.3.fill", "Los avisos, por los altavoces del coche",
                      "Entra como una llamada: el coche pausa o baja la música y lo dice por sus altavoces, aunque uses su navegador o su radio. Sin CarPlay y sin cambiar de fuente.")
                punto("location.fill", "Se pone en marcha sola",
                      "Detecta que vas en coche y empieza a vigilar sin que tengas que abrir la app. Al aparcar se apaga sola.")
                punto("nosign", "Sin anuncios",
                      "Ni el anuncio al abrir ni el de abajo.")
                punto("checkmark.circle", "Gratis siempre",
                      "Los avisos de radares fijos y de tramo por el altavoz del iPhone no se pagan nunca.")

                VStack(spacing: 10) {
                    Button { cerrar(); verPremium() } label: {
                        Text(etapa == .inicio ? "Ver Premium" : "Pasarme a Premium")
                            .font(.headline).frame(maxWidth: .infinity).padding(.vertical, 6)
                    }
                    .buttonStyle(.borderedProminent)
                    Button(etapa == .inicio ? "Empezar a probarlo gratis" : "Ahora no") { cerrar() }
                        .frame(maxWidth: .infinity)
                }
                .padding(.top, 6)
            }
            .padding(24)
        }
    }

    private var titulo: String {
        switch etapa {
        case .inicio: return "Bienvenido a Chivato Radar"
        case .acaba: return dias == 1 ? "Queda 1 día de prueba" : "Quedan \(dias) días de prueba"
        case .terminada: return "La prueba ha terminado"
        }
    }

    private var entrada: String {
        switch etapa {
        case .inicio:
            return "Te avisa de los radares fijos y de tramo que tienes delante. Durante \(Modelo.diasDePrueba) días tienes todo el Premium gratis para que lo pruebes en el coche, sin pagar nada y sin dar ninguna tarjeta."
        case .acaba:
            return "Después, los avisos seguirán funcionando gratis por el altavoz del iPhone, pero perderás esto:"
        case .terminada:
            return "Los avisos siguen funcionando gratis por el altavoz del iPhone. Con Premium vuelves a tener:"
        }
    }

    private func punto(_ icono: String, _ titulo: String, _ texto: String) -> some View {
        HStack(alignment: .top, spacing: 14) {
            Image(systemName: icono)
                .font(.title3)
                .foregroundColor(.accentColor)
                .frame(width: 30)
            VStack(alignment: .leading, spacing: 3) {
                Text(titulo).font(.headline)
                Text(texto).font(.subheadline).foregroundColor(.secondary)
            }
        }
    }
}
