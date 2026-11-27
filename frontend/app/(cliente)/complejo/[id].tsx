import { useLocalSearchParams, useRouter } from 'expo-router';
import { Image, ScrollView, Text, View } from 'react-native';
import { Badge, Body, Button, Card, Empty, ErrorView, H2, Loading, Photo, Row, Screen } from '@/components/ui';
import { useAsync } from '@/hooks/useAsync';
import { complejoService } from '@/services/complejoService';
import { colors } from '@/theme';
import { money } from '@/utils/format';

export default function ComplejoDetalle() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const cid = Number(id);
  const router = useRouter();
  const c = useAsync(() => complejoService.obtener(cid), [cid]);
  const canchas = useAsync(() => complejoService.canchas(cid), [cid]);

  if (c.loading && !c.data) return <Screen title="Complejo" back><Loading /></Screen>;
  if (c.error || !c.data) return <Screen title="Complejo" back><ErrorView message={c.error ?? 'No encontrado'} onRetry={c.reload} /></Screen>;
  const x = c.data;
  return (
    <Screen title={x.nombre} subtitle={`${x.ciudad ?? ''}`} back>
      {x.fotos.length > 0 ? (
        <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 12 }}>
          {x.fotos.map((f) => (
            <Image key={f} source={{ uri: f }} style={{ width: 280, height: 180, borderRadius: 14, marginRight: 10, backgroundColor: colors.cardAlt }} />
          ))}
        </ScrollView>
      ) : (
        <View style={{ marginBottom: 12 }}><Photo height={180} /></View>
      )}
      <Card>
        <Body>{x.descripcion ?? 'Sin descripción'}</Body>
        <View style={{ height: 8 }} />
        <Body muted>📍 {x.direccion ?? '—'}</Body>
        <Body muted>🕒 {x.horaApertura.slice(0, 5)} - {x.horaCierre.slice(0, 5)}</Body>
        <View style={{ height: 8 }} />
        <Row>{x.deportes.map((d) => <Badge key={d} label={d} tone="ok" />)}</Row>
      </Card>
      <H2>Canchas</H2>
      {canchas.loading && !canchas.data ? (
        <Loading />
      ) : canchas.error ? (
        <ErrorView message={canchas.error} onRetry={canchas.reload} />
      ) : (canchas.data ?? []).length === 0 ? (
        <Empty title="Sin canchas disponibles" />
      ) : (
        (canchas.data ?? []).map((k) => (
          <Card key={k.id} onPress={() => router.push(`/(cliente)/cancha/${k.id}`)}>
            <Row>
              <View style={{ flex: 1 }}>
                <Text style={{ color: colors.text, fontWeight: '800', fontSize: 16 }}>{k.nombre}</Text>
                <Body muted>{k.deporte}</Body>
              </View>
              <Text style={{ color: colors.primary, fontWeight: '800' }}>{money(k.precioHora)}/h</Text>
            </Row>
            <View style={{ height: 8 }} />
            <Button small title="Reservar" onPress={() => router.push(`/(cliente)/reservar/${k.id}`)} />
          </Card>
        ))
      )}
    </Screen>
  );
}

