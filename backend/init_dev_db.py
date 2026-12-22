"""Inicializa la base de datos local de desarrollo con los mismos datos de sql/seed.sql."""

from app.core.security import hash_password
from app.db.database import Base, SessionLocal, engine
from app.models.models import Capitulo, Categoria, Lugar, Usuario


def seed() -> None:
    Base.metadata.create_all(bind=engine)
    db = SessionLocal()
    try:
        clave_demo = hash_password("Illari123!")
        usuarios = [
            Usuario(id=1, nombre="Viajero Demo", email="viajero@illary.pe", password_hash=clave_demo, rol="usuario"),
            Usuario(id=2, nombre="Negocio Demo", email="negocio@illary.pe", password_hash=clave_demo, rol="negocio"),
            Usuario(id=3, nombre="Admin Illari", email="admin@illary.pe", password_hash=clave_demo, rol="admin"),
        ]
        for u in usuarios:
            if not db.query(Usuario).filter(Usuario.email == u.email).first():
                db.add(u)

        categorias = [
            Categoria(id=1, nombre="Cultura e Historia", tipo="atractivo"),
            Categoria(id=2, nombre="Naturaleza y Lago", tipo="atractivo"),
            Categoria(id=3, nombre="Miradores", tipo="atractivo"),
            Categoria(id=4, nombre="Gastronomía Puneña", tipo="restaurante"),
            Categoria(id=5, nombre="Hospedaje", tipo="hospedaje"),
            Categoria(id=6, nombre="Transporte Lacustre", tipo="transporte"),
            Categoria(id=7, nombre="Artesanía y Servicios", tipo="servicio"),
        ]
        for c in categorias:
            if not db.get(Categoria, c.id):
                db.add(c)
        db.flush()

        lugares = [
            Lugar(id=1, tipo="atractivo", nombre="Islas Flotantes de los Uros", descripcion="Conjunto de islas artificiales construidas con totora sobre el Lago Titicaca.", categoria_id=2, lat=-15.8194, lng=-69.9722, direccion="Bahía de Puno, Lago Titicaca", horario="07:00 - 17:00", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=2, tipo="atractivo", nombre="Plaza Mayor de Puno", descripcion="Corazón histórico de la ciudad frente a la Basílica Catedral.", categoria_id=1, lat=-15.8402, lng=-70.0280, direccion="Jr. Lima con Jr. Deustua, Puno", horario="24 horas", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=3, tipo="atractivo", nombre="Mirador Kuntur Wasi", descripcion="Mirador panorámico con escultura del cóndor andino y vista al lago.", categoria_id=3, lat=-15.8456, lng=-70.0329, direccion="Cerro Kuntur Wasi, Puno", horario="06:00 - 19:00", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=4, tipo="atractivo", nombre="Mirador Puma Uta", descripcion="Mirador norte con vista amplia a la bahía interior de Puno.", categoria_id=3, lat=-15.8260, lng=-70.0218, direccion="Alto Puno, Puno", horario="06:00 - 19:00", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=5, tipo="atractivo", nombre="Complejo Arqueológico de Sillustani", descripcion="Chullpas funerarias preincas e incas junto a la laguna Umayo.", categoria_id=1, lat=-15.7214, lng=-70.1583, direccion="Península de Umayo, Puno", horario="08:30 - 17:00", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=6, tipo="atractivo", nombre="Isla Taquile", descripcion="Isla reconocida por su arte textil tradicional y paisajes del Titicaca.", categoria_id=2, lat=-15.7717, lng=-69.6836, direccion="Lago Titicaca, Puno", horario="07:00 - 16:30", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=7, tipo="atractivo", nombre="Parque Pino", descripcion="Tradicional plazuela céntrica punto de encuentro cultural y peatonal.", categoria_id=1, lat=-15.8380, lng=-70.0265, direccion="Jr. Lima cdra. 2, Puno", horario="24 horas", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=8, tipo="atractivo", nombre="Arco Deustua", descripcion="Monumento histórico de piedra construido en memoria de la independencia.", categoria_id=1, lat=-15.8355, lng=-70.0273, direccion="Jr. Independencia, Puno", horario="24 horas", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=9, tipo="restaurante", nombre="La Choza de Oscar (Muestra)", descripcion="Cocina regional con trucha del Titicaca, quinua y chairo puneño.", categoria_id=4, lat=-15.8391, lng=-70.0272, direccion="Jr. Lima 432, Puno", horario="11:30 - 22:00", contacto="+51 951 000 101", estado="publicado", dueno_id=2, es_muestra=True),
            Lugar(id=10, tipo="restaurante", nombre="Sabores del Lago (Muestra)", descripcion="Platos típicos andinos y cafés calientes para el frío altiplánico.", categoria_id=4, lat=-15.8412, lng=-70.0259, direccion="Jr. Puno 215, Puno", horario="08:00 - 21:30", contacto="+51 951 000 102", estado="publicado", dueno_id=2, es_muestra=True),
            Lugar(id=11, tipo="hospedaje", nombre="Posada Amanecer Titicaca (Muestra)", descripcion="Alojamiento acogedor cercano al puerto y zona céntrica.", categoria_id=5, lat=-15.8374, lng=-70.0195, direccion="Av. Titicaca 180, Puno", horario="24 horas", contacto="+51 951 000 103", estado="publicado", dueno_id=2, es_muestra=True),
            Lugar(id=12, tipo="hospedaje", nombre="Hostal Kuntur (Muestra)", descripcion="Habitaciones calefaccionadas con desayuno andino incluido.", categoria_id=5, lat=-15.8407, lng=-70.0294, direccion="Jr. Arequipa 310, Puno", horario="24 horas", contacto="+51 951 000 104", estado="publicado", dueno_id=2, es_muestra=True),
            Lugar(id=13, tipo="transporte", nombre="Embarcadero Puerto Muelle Puno", descripcion="Punto principal de salida de lanchas turísticas hacia Uros y Taquile.", categoria_id=6, lat=-15.8352, lng=-70.0156, direccion="Av. Sesquicentenario s/n, Puno", horario="06:30 - 16:30", contacto="+51 951 000 105", estado="publicado", dueno_id=None, es_muestra=True),
            Lugar(id=14, tipo="servicio", nombre="Casa del Artesano Puno (Muestra)", descripcion="Tejidos de alpaca, cerámica tradicional y souvenirs locales.", categoria_id=7, lat=-15.8396, lng=-70.0268, direccion="Jr. Lima 345, Puno", horario="09:00 - 20:00", contacto="+51 951 000 106", estado="publicado", dueno_id=2, es_muestra=True),
            Lugar(id=15, tipo="atractivo", nombre="Cerrito Huajsapata", descripcion="Mirador histórico con monumento a Manco Cápac y vista al centro.", categoria_id=3, lat=-15.8432, lng=-70.0298, direccion="Huajsapata, Puno", horario="07:00 - 18:30", contacto="", estado="publicado", dueno_id=None, es_muestra=True),
        ]
        for l in lugares:
            l.imagen_url = f"/static/lugares/lugar_{l.id}.jpg"
            existente = db.get(Lugar, l.id)
            if not existente:
                db.add(l)
            elif not existente.imagen_url:
                existente.imagen_url = l.imagen_url
        db.flush()

        capitulos = [
            Capitulo(id=1, lugar_id=1, orden=1, titulo="El origen en la totora", texto="Las comunidades Uros tejieron islas flotantes usando raíces de khili y cañas de totora para habitar el lago.", consejo_guia="Lleva bloqueador y gorro: la radiación en el lago es alta incluso con frío."),
            Capitulo(id=2, lugar_id=1, orden=2, titulo="Vida sobre el agua", texto="Cada isla renueva periódicamente su capa superior de totora y mantiene escuelas, cocinas y miradores propios.", consejo_guia="Prefiere embarcaciones formales desde el Puerto Muelle temprano por la mañana."),
            Capitulo(id=3, lugar_id=2, orden=1, titulo="Catedral y piedra volcánica", texto="La Basílica Catedral de Puno destaca por su portada barroca mestiza tallada en piedra durante el siglo XVIII.", consejo_guia="Recorre el jirón Lima al atardecer cuando se iluminan las fachadas."),
            Capitulo(id=4, lugar_id=5, orden=1, titulo="Chullpas frente al Umayo", texto="Las torres funerarias de Sillustani alcanzan hasta 12 metros y muestran el paso de la cultura Colla a la Inca.", consejo_guia="Camina despacio al subir por la altitud (casi 3,900 m s. n. m.)."),
        ]
        for cap in capitulos:
            if not db.get(Capitulo, cap.id):
                db.add(cap)

        db.commit()
        print(f"DB lista: {db.query(Usuario).count()} usuarios, {db.query(Lugar).count()} lugares, {db.query(Capitulo).count()} capitulos.")
    finally:
        db.close()


if __name__ == "__main__":
    seed()
