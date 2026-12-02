// Test screen for nitro-ui-share. Every button calls the API and prints the result in the status line.
import { useMemo, useState } from 'react'
import { TapGestureRecognizer, Text, View } from 'nitro-ui-renderer'
import { Share } from 'nitro-ui-share'

function Button({ label, onPress }: { label: string; onPress: () => void }) {
  const tap = useMemo(() => {
    const recognizer = new TapGestureRecognizer()
    recognizer.onTap = () => onPress()
    return recognizer
  }, [onPress])
  return (
    <Text layout={{ paddingVertical: 10, paddingHorizontal: 14, marginBottom: 4 }} fontSize={17} gestureRecognizers={[tap]}>
      {label}
    </Text>
  )
}

export function App() {
  const [log, setLog] = useState('Ready')
  const report = (line: string) => setLog(line)
  const fail = (error: unknown) => report(`Error: ${error instanceof Error ? error.message.split('\n')[0] : String(error)}`)

  return (
    <View layout={{ flex: 1, paddingTop: 80, paddingHorizontal: 24 }}>
      <Text fontSize={28} fontWeight="bold">nitro-ui-share</Text>
      <Text layout={{ marginVertical: 12 }}>{log}</Text>
      <Button label="share(text + url)" onPress={() => {
        Share.share({ text: 'Hello from NitroUI', url: 'https://nitro-ui.com', title: 'NitroUI' })
          .then(result => report(`share: ${result.status} ${result.activityType ?? ''}`), fail)
      }} />
      <Button label="share(text)" onPress={() => { Share.share({ text: 'Just text' }).then(result => report(`share: ${result.status}`), fail) }} />
      <Button label="share({}) → should reject" onPress={() => { Share.share({}).then(result => report(`unexpected: ${result.status}`), fail) }} />
      <Button label="share(bad url) → should reject" onPress={() => { Share.share({ url: 'not a url' }).then(result => report(`unexpected: ${result.status}`), fail) }} />
    </View>
  )
}
