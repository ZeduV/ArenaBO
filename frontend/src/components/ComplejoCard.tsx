import { useRouter } from 'expo-router';
import { Text, View } from 'react-native';
import { colors } from '@/theme';
import type { Complejo } from '@/types';
import { money } from '@/utils/format';
import { Badge, Body, Card, Photo, Row } from './ui';

export function ComplejoCard({ c }: { c: Complejo }) {
  const router = useRouter();
  return (
    <Card onPress={() => router.push(`/(cliente)/complejo/${c.id}`)}>
      <Photo uri={c.fotos[0]} height={140} />
      <View style={{ height: 10 }} />
      <Text style={{ color: colors.text, fontSize: 18, fontWeight: '800' }}>{c.nombre}</Text>
      <Body muted>
        📍 {c.ciudad ?? '—'} · {c.direccion ?? ''}
      </Body>
      <Body muted>
        🕒 {c.horaApertura.slice(0, 5)} - {c.horaCierre.slice(0, 5)}
      </Body>
      <View style={{ height: 8 }} />
      <Row>
        {c.deportes.map((d) => (
          <Badge key={d} label={d} tone="ok" />
        ))}
        <View style={{ flex: 1 }} />
        <Text style={{ color: colors.primary, fontWeight: '800' }}>{c.precioDesde != null ? `Desde ${money(c.precioDesde)}/h` : ''}</Text>
      </Row>
    </Card>
  );
}

