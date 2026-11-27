import { Text } from 'react-native';
import { useRouter } from 'expo-router';
import { Body, Card, Row, Screen } from './ui';
import { colors } from '@/theme';

export interface MenuItem {
  emoji: string;
  title: string;
  hint: string;
  href: string;
}

export function MoreMenu({ title, items }: { title: string; items: MenuItem[] }) {
  const router = useRouter();
  return (
    <Screen title={title}>
      {items.map((i) => (
        <Card key={i.href} onPress={() => router.push(i.href)}>
          <Row>
            <Text style={{ fontSize: 26 }}>{i.emoji}</Text>
            <Text style={{ color: colors.text, fontWeight: '700', fontSize: 16, flex: 1 }}>{i.title}</Text>
            <Text style={{ color: colors.muted, fontSize: 22 }}>›</Text>
          </Row>
          <Body muted>{i.hint}</Body>
        </Card>
      ))}
    </Screen>
  );
}

