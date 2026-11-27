import { useLocalSearchParams, useRouter } from 'expo-router';
import { Image, ScrollView, View } from 'react-native';
import { Badge, Body, Button, Card, ErrorView, Loading, Photo, Row, Screen } from '@/components/ui';
import { useAsync } from '@/hooks/useAsync';
import { complejoService } from '@/services/complejoService';
import { colors } from '@/theme';
import { money } from '@/utils/format';

export default function CanchaDetalle() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const cid = Number(id);
  const router = useRouter();
  const c = useAsync(() => complejoService.cancha(cid), [cid]);

  if (c.loading && !c.data) return <Screen title="Cancha" back><Loading /></Screen>;
  if (c.error || !c.data) return <Screen title="Cancha" back><ErrorView message={c.error ?? 'No encontrada'} onRetry={c.reload} /></Screen>;
  const x = c.data;
  return (
    <Screen title={x.nombre} subtitle={x.deporte} back>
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
        <Row>
          <Badge label={x.deporte} tone="ok" />
          <Badge label={x.activa ? 'Activa' : 'Inactiva'} tone={x.activa ? 'ok' : 'bad'} />
        </Row>
        <View style={{ height: 8 }} />
        <Body>{x.descripcion ?? 'Sin descripción'}</Body>
        <View style={{ height: 8 }} />
        <Body style={{ color: colors.primary, fontSize: 22, fontWeight: '800' }}>{money(x.precioHora)} / hora</Body>
      </Card>
      <Button title="Elegir fecha y horario" onPress={() => router.push(`/(cliente)/reservar/${x.id}`)} disabled={!x.activa} />
      <Button title="Ver complejo" variant="ghost" onPress={() => router.push(`/(cliente)/complejo/${x.complejoId}`)} />
    </Screen>
  );
}

